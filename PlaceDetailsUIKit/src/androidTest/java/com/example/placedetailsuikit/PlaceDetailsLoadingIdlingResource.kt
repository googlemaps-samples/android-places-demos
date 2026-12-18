// Copyright 2026 Google LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//   http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package com.example.placedetailsuikit

import android.app.Activity
import android.view.View
import android.view.ViewTreeObserver
import androidx.annotation.IdRes
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.IdlingRegistry
import androidx.test.espresso.IdlingResource

/**
 * Espresso [IdlingResource] that observes a loading indicator [View] via [ViewTreeObserver] and
 * transitions to idle once the indicator is no longer visible, without production test hooks.
 */
class PlaceDetailsLoadingIdlingResource(private val resourceName: String, private val loadingIndicator: View) :
    IdlingResource,
    ViewTreeObserver.OnGlobalLayoutListener {

    @Volatile
    private var resourceCallback: IdlingResource.ResourceCallback? = null

    init {
        loadingIndicator.viewTreeObserver.addOnGlobalLayoutListener(this)
    }

    override fun getName(): String = resourceName

    override fun isIdleNow(): Boolean {
        val idle = loadingIndicator.visibility != View.VISIBLE
        if (idle) {
            resourceCallback?.onTransitionToIdle()
        }
        return idle
    }

    override fun registerIdleTransitionCallback(callback: IdlingResource.ResourceCallback?) {
        resourceCallback = callback
    }

    override fun onGlobalLayout() {
        isIdleNow()
    }

    /** Detaches the layout listener from [loadingIndicator]. */
    fun detach() {
        val observer = loadingIndicator.viewTreeObserver
        if (observer.isAlive) {
            observer.removeOnGlobalLayoutListener(this)
        }
    }

    companion object {
        /**
         * Registers a [PlaceDetailsLoadingIdlingResource] for the loading indicator view with
         * [indicatorId] in [scenario], unregistering any previously active resource first.
         */
        fun <A : Activity> registerForScenario(
            scenario: ActivityScenario<A>,
            @IdRes indicatorId: Int,
            resourceName: String,
            previous: PlaceDetailsLoadingIdlingResource?,
        ): PlaceDetailsLoadingIdlingResource? {
            unregister(previous)
            var resource: PlaceDetailsLoadingIdlingResource? = null
            scenario.onActivity { activity ->
                val indicator = activity.findViewById<View>(indicatorId)
                resource = PlaceDetailsLoadingIdlingResource(resourceName, indicator)
            }
            return resource?.also { IdlingRegistry.getInstance().register(it) }
        }

        /** Unregisters and detaches [resource] when non-null. */
        fun unregister(resource: PlaceDetailsLoadingIdlingResource?) {
            resource?.let {
                it.detach()
                IdlingRegistry.getInstance().unregister(it)
            }
        }
    }
}
