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

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDialogFragment
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.example.common_ui.catalog.Framework
import com.example.common_ui.catalog.SampleItem
import com.example.common_ui.catalog.compose.SampleDetailContent
import com.google.android.material.R as MaterialR

/**
 * Read-only "About & APIs" dialog for sample activities in `:common-ui`.
 *
 * Displays the sample's purpose, acceptance criteria, key API calls, and cross-framework
 * switcher without any dependency on the debug-only `:reviewer` module or Room database.
 */
class SampleAboutDialogFragment : AppCompatDialogFragment() {

    private var sample: SampleItem? = null
    private var currentFramework: Framework = Framework.KOTLIN_VIEWS
    private var onLaunchRequested: ((SampleItem, Framework) -> Unit)? = null

    companion object {
        private const val ARG_SAMPLE = "arg_sample"
        private const val ARG_FRAMEWORK = "arg_framework"

        @JvmStatic
        @JvmOverloads
        fun newInstance(
            sample: SampleItem,
            framework: Framework,
            onLaunch: ((SampleItem, Framework) -> Unit)? = null,
        ): SampleAboutDialogFragment = SampleAboutDialogFragment().apply {
            arguments = Bundle().apply {
                putSerializable(ARG_SAMPLE, sample)
                putSerializable(ARG_FRAMEWORK, framework)
            }
            this.onLaunchRequested = onLaunch
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, MaterialR.style.Theme_Material3_DayNight_NoActionBar)
        sample = arguments?.getSerializable(ARG_SAMPLE) as? SampleItem
        currentFramework = (arguments?.getSerializable(ARG_FRAMEWORK) as? Framework) ?: Framework.KOTLIN_VIEWS
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MaterialTheme {
                    val s = sample
                    if (s != null) {
                        SampleDetailContent(
                            sample = s,
                            targetFqcn = s.getTargetFqcn(currentFramework),
                            framework = currentFramework,
                            isReviewerMode = false,
                            existingEvaluation = null,
                            onDismiss = { dismiss() },
                            onSaveEvaluation = { _, _ -> },
                            onLaunch = { targetFw ->
                                dismiss()
                                onLaunchRequested?.invoke(s, targetFw)
                            },
                        )
                    }
                }
            }
        }
}
