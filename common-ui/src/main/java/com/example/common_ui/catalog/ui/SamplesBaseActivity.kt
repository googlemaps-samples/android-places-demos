/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.common_ui.catalog.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.example.common_ui.R
import com.example.common_ui.catalog.Framework
import com.example.common_ui.catalog.Sample
import com.example.common_ui.catalog.SampleCatalogRegistry
import com.example.common_ui.catalog.SampleItem
import com.example.common_ui.catalog.compose.CatalogActivity
import com.example.common_ui.catalog.toSampleItem
import java.util.ServiceLoader
import android.R as AndroidR

/**
 * Base activity for View-based sample activities in `:common-ui` that provides:
 * - Edge-to-edge system bar insets handling
 * - Action bar options menu for "About & APIs" ([SampleAboutDialogFragment]) and
 *   cross-framework switching (Kotlin Views / Java Views / Jetpack Compose)
 * - Back navigation to the Unified Sample Catalog when launched directly as a task root
 * - Optional debug-only [SampleReviewerHook] delegation discovered via [ServiceLoader]
 *   when `:reviewer` is included via `debugImplementation`.
 */
open class SamplesBaseActivity : AppCompatActivity() {

    protected open val activityFramework: Framework = Framework.KOTLIN_VIEWS
    protected var currentSampleMetadata: SampleItem? = null

    private val reviewerHook: SampleReviewerHook?
        get() = discoveredReviewerHook

    protected val isReviewerMode: Boolean
        get() = reviewerHook?.isReviewerMode(this) == true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        val isLightTheme = resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_NO
        insetsController.isAppearanceLightStatusBars = isLightTheme

        val contentView = findViewById<View>(AndroidR.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(contentView) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom)
            WindowInsetsCompat.CONSUMED
        }

        resolveSampleMetadata()
        onBackPressedDispatcher.addCallback(this) {
            navigateBackToCatalog()
        }
    }

    private fun resolveSampleMetadata() {
        val sampleId = intent.getStringExtra(UnifiedCatalogActivity.EXTRA_SAMPLE_ID)
        currentSampleMetadata = SampleCatalogRegistry.findById(sampleId)
            ?: SampleCatalogRegistry.findById(this::class.java.name)
            ?: this::class.java.getAnnotation(Sample::class.java)?.toSampleItem(this::class.java.name)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        super.onCreateOptionsMenu(menu)
        val metadata = currentSampleMetadata ?: return true

        val hook = reviewerHook
        if (hook != null && hook.isReviewerMode(this)) {
            hook.onCreateOptionsMenu(this, menu, metadata, activityFramework)
        } else {
            menu.add(0, MENU_INFO, 0, "About & APIs")
                .setIcon(R.drawable.ic_info_outline)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
        }

        val altFrameworks = metadata.getAlternativeFrameworks(activityFramework)
        altFrameworks.forEachIndexed { idx, altFw ->
            menu.add(0, MENU_SWITCH_FRAMEWORK_BASE + altFw.ordinal, 10 + idx, "Switch to ${altFw.displayName}")
                .setIcon(R.drawable.ic_swap_framework)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER)
        }

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val metadata = currentSampleMetadata
        if (item.itemId == AndroidR.id.home) {
            navigateBackToCatalog()
            return true
        }

        val hook = reviewerHook
        if (metadata != null && hook != null && hook.isReviewerMode(this)) {
            if (hook.onOptionsItemSelected(this, item, metadata, activityFramework, ::navigateBackToCatalog)) {
                return true
            }
        }

        return when (item.itemId) {
            MENU_INFO -> {
                if (metadata != null) {
                    val dialog = SampleAboutDialogFragment.newInstance(
                        sample = metadata,
                        framework = activityFramework,
                        onLaunch = { s, fw -> launchAlternativeSample(s, fw) },
                    )
                    dialog.show(supportFragmentManager, "SampleAboutDialogFragment")
                }
                true
            }

            in MENU_SWITCH_FRAMEWORK_BASE until (MENU_SWITCH_FRAMEWORK_BASE + Framework.entries.size) -> {
                val targetOrdinal = item.itemId - MENU_SWITCH_FRAMEWORK_BASE
                val targetFw = Framework.entries.getOrNull(targetOrdinal)
                if (metadata != null && targetFw != null) {
                    if (hook != null && hook.isReviewerMode(this)) {
                        hook.launchSample(this, metadata, targetFw)
                    } else {
                        launchAlternativeSample(metadata, targetFw)
                    }
                }
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun launchAlternativeSample(sample: SampleItem, framework: Framework) {
        val className = sample.getActivityForFramework(framework)
        if (className.isNullOrBlank()) {
            Toast.makeText(
                this,
                "No ${framework.displayName} implementation available for ${sample.title}",
                Toast.LENGTH_SHORT,
            ).show()
            return
        }

        val targetPackage = SampleItem.resolveTargetPackage(
            activityClassName = className,
            framework = framework,
            fallbackPackage = packageName,
        )

        val launchIntent = Intent().apply {
            setClassName(targetPackage, className)
            putExtra(UnifiedCatalogActivity.EXTRA_SAMPLE_ID, sample.id)
            putExtra("extra_sample_id", sample.id)
        }

        try {
            if (launchIntent.resolveActivity(packageManager) != null) {
                startActivity(launchIntent)
                finish()
            } else {
                Toast.makeText(
                    this,
                    "${framework.displayName} app ($targetPackage) is not installed.\n" +
                        "Run ./gradlew installAllDebug to install all modules.",
                    Toast.LENGTH_LONG,
                ).show()
            }
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(
                this,
                "${framework.displayName} app ($targetPackage) is not installed.\n" +
                    "Run ./gradlew installAllDebug to install all modules.",
                Toast.LENGTH_LONG,
            ).show()
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Could not launch ${sample.title}: ${e.message}",
                Toast.LENGTH_LONG,
            ).show()
        }
    }

    protected fun navigateBackToCatalog() {
        if (isTaskRoot) {
            val hook = reviewerHook
            if (hook == null || !hook.isReviewerMode(this) || !hook.navigateBackToReviewer(this)) {
                try {
                    val intent = Intent().setClassName(
                        packageName,
                        CatalogActivity::class.java.name,
                    )
                    startActivity(intent)
                } catch (e: Exception) {
                    // Fallback
                }
            }
        }
        finish()
    }

    companion object {
        private const val MENU_INFO = 2001
        private const val MENU_SWITCH_FRAMEWORK_BASE = 2010

        private val discoveredReviewerHook: SampleReviewerHook? by lazy {
            ServiceLoader.load(SampleReviewerHook::class.java).firstOrNull()
        }
    }
}
