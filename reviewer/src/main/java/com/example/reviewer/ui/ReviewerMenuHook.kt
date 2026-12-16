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

package com.example.reviewer.ui

import android.content.Intent
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.common_ui.R
import com.example.common_ui.catalog.Framework
import com.example.common_ui.catalog.ReviewStatus
import com.example.common_ui.catalog.SampleItem
import com.example.common_ui.catalog.ui.SampleReviewerHook
import com.example.reviewer.compose.ReviewerActivity
import com.example.reviewer.repository.SampleReviewRepository
import kotlinx.coroutines.launch
import com.example.reviewer.R as ReviewerR

/**
 * Debug-only [SampleReviewerHook] implementation discovered via `ServiceLoader`
 * when `:reviewer` is attached to an app via `debugImplementation`.
 *
 * Keeps Room, screen capture, and grading dialogs completely out of `:common-ui` and
 * release APKs while preserving full Reviewer Mode controls in debug builds.
 */
class ReviewerMenuHook : SampleReviewerHook {

    override fun isReviewerMode(activity: AppCompatActivity): Boolean =
        activity.intent.getBooleanExtra(EXTRA_IS_REVIEWER_MODE, false)

    override fun onCreateOptionsMenu(
        activity: AppCompatActivity,
        menu: Menu,
        metadata: SampleItem,
        framework: Framework,
    ) {
        menu.add(0, MENU_PASS, 0, "Good Job (Pass)")
            .setIcon(ReviewerR.drawable.ic_thumb_up)
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)

        menu.add(0, MENU_NEEDS_WORK, 1, "Something's Wrong")
            .setIcon(ReviewerR.drawable.ic_warning_bug)
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)

        menu.add(0, MENU_NEXT_UNCHECKED, 2, "Next Unchecked")
            .setIcon(R.drawable.ic_skip_next)
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)

        menu.add(0, MENU_INFO, 3, "Criteria & Purpose")
            .setIcon(ReviewerR.drawable.ic_info_outline)
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER)

        menu.add(0, MENU_PREV_SAMPLE, 4, "Previous Sample")
            .setIcon(ReviewerR.drawable.ic_skip_previous)
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER)

        menu.add(0, MENU_RESET_STATUS, 5, "Reset to Unchecked")
            .setIcon(R.drawable.ic_undo)
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER)
    }

    override fun onOptionsItemSelected(
        activity: AppCompatActivity,
        item: MenuItem,
        metadata: SampleItem,
        framework: Framework,
        onNavigateBack: () -> Unit,
    ): Boolean {
        val reviewRepository = SampleReviewRepository.getInstance(activity)
        return when (item.itemId) {
            MENU_INFO -> {
                val sheet = SampleExpectationsBottomSheet.newInstance(
                    sample = metadata,
                    framework = framework,
                    isReviewerMode = true,
                    onLaunch = { s, fw ->
                        SampleReviewRepository.launchSample(activity, s, fw, isReviewerMode = true)
                    },
                )
                sheet.show(activity.supportFragmentManager, "SampleExpectationsBottomSheet")
                true
            }

            MENU_PASS -> {
                ReviewEvaluationDialog.show(activity, metadata, framework, ReviewStatus.PASSING)
                true
            }

            MENU_NEEDS_WORK -> {
                ReviewEvaluationDialog.show(activity, metadata, framework, ReviewStatus.NEEDS_WORK)
                true
            }

            MENU_NEXT_UNCHECKED -> {
                activity.lifecycleScope.launch {
                    val next = reviewRepository.getNextUncheckedSample(metadata.id, framework)
                    if (next != null) {
                        SampleReviewRepository.launchSample(activity, next, framework, isReviewerMode = true)
                    } else {
                        Toast.makeText(
                            activity,
                            "🎉 All ${framework.displayName} samples reviewed!",
                            Toast.LENGTH_LONG,
                        ).show()
                        onNavigateBack()
                    }
                }
                true
            }

            MENU_PREV_SAMPLE -> {
                activity.lifecycleScope.launch {
                    val prev = reviewRepository.getPreviousSample(metadata.id, framework)
                    if (prev != null) {
                        SampleReviewRepository.launchSample(activity, prev, framework, isReviewerMode = true)
                    }
                }
                true
            }

            MENU_RESET_STATUS -> {
                val targetFqcn = metadata.getTargetFqcn(framework)
                reviewRepository.deleteEvaluation(targetFqcn) {
                    Toast.makeText(activity, "Reverted ${metadata.title} to Unchecked", Toast.LENGTH_SHORT).show()
                }
                true
            }

            else -> false
        }
    }

    override fun navigateBackToReviewer(activity: AppCompatActivity): Boolean = try {
        val intent = Intent().setClassName(activity.packageName, ReviewerActivity::class.java.name)
        activity.startActivity(intent)
        true
    } catch (e: Exception) {
        false
    }

    override fun launchSample(activity: AppCompatActivity, sample: SampleItem, framework: Framework) {
        SampleReviewRepository.launchSample(activity, sample, framework, isReviewerMode = true)
    }

    companion object {
        private const val EXTRA_IS_REVIEWER_MODE = "extra_is_reviewer_mode"
        private const val MENU_INFO = 2001
        private const val MENU_PASS = 2003
        private const val MENU_NEEDS_WORK = 2004
        private const val MENU_NEXT_UNCHECKED = 2005
        private const val MENU_PREV_SAMPLE = 2006
        private const val MENU_RESET_STATUS = 2007
    }
}
