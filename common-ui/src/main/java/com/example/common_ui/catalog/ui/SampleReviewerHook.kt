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

import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.example.common_ui.catalog.Framework
import com.example.common_ui.catalog.SampleItem

/**
 * Optional ServiceLoader SPI allowing the debug-only `:reviewer` module to attach
 * QA grading controls and reviewer navigation to [SamplesBaseActivity] without
 * requiring `:common-ui` or release builds to depend on `:reviewer`.
 */
interface SampleReviewerHook {

    /**
     * Returns true when [activity] was launched in interactive Reviewer Mode.
     */
    fun isReviewerMode(activity: AppCompatActivity): Boolean

    /**
     * Populates reviewer-mode action bar menu items for [activity].
     */
    fun onCreateOptionsMenu(activity: AppCompatActivity, menu: Menu, metadata: SampleItem, framework: Framework)

    /**
     * Handles a reviewer-mode options menu selection. Returns true if consumed.
     */
    fun onOptionsItemSelected(
        activity: AppCompatActivity,
        item: MenuItem,
        metadata: SampleItem,
        framework: Framework,
        onNavigateBack: () -> Unit,
    ): Boolean

    /**
     * Launches the reviewer dashboard when navigating back from a task-root sample in Reviewer Mode.
     * Returns true if handled.
     */
    fun navigateBackToReviewer(activity: AppCompatActivity): Boolean

    /**
     * Launches [sample] for [framework] while preserving Reviewer Mode state.
     */
    fun launchSample(activity: AppCompatActivity, sample: SampleItem, framework: Framework)
}
