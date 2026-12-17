// Copyright 2025 Google LLC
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

package com.example.placedetailsuikit.full

import android.Manifest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.IdlingRegistry
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import com.example.placedetailsuikit.PlaceDetailsLoadingIdlingResource
import com.example.placedetailsuikit.R
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PointOfInterest
import org.hamcrest.CoreMatchers.not
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented tests for [FullConfigurablePlaceDetailsActivity].
 * These tests verify the UI behavior related to the configuration dialog and state restoration
 * for the full Place Details Fragment.
 */
@RunWith(AndroidJUnit4::class)
class FullConfigurablePlaceDetailsActivityInstrumentedTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<FullConfigurablePlaceDetailsActivity>()

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    )

    private var activeIdlingResource: PlaceDetailsLoadingIdlingResource? = null

    @After
    fun tearDown() {
        activeIdlingResource?.let {
            IdlingRegistry.getInstance().unregister(it)
            activeIdlingResource = null
        }
    }

    private fun registerPlaceLoadIdlingResource() {
        tearDown()
        var resource: PlaceDetailsLoadingIdlingResource? = null
        composeTestRule.activityRule.scenario.onActivity { activity ->
            resource = PlaceDetailsLoadingIdlingResource("FullConfigurablePlaceLoad") {
                activity.isPlaceDetailsLoading
            }.also { idling ->
                activity.onPlaceLoadStateChanged = { idling.notifyStateChanged() }
            }
        }
        resource?.let {
            activeIdlingResource = it
            IdlingRegistry.getInstance().register(it)
        }
    }

    @Test
    fun test_configureDialogOpensAndDismisses() {
        onView(withId(R.id.configure_button)).perform(click())

        composeTestRule.onNodeWithText("Selected Content").assertIsDisplayed()
        composeTestRule.onNodeWithText("Unselected Content").assertIsDisplayed()
        composeTestRule.onNodeWithText("Rating").assertIsDisplayed()

        onView(withText("Close")).perform(click())
        composeTestRule.onNodeWithText("Selected Content").assertDoesNotExist()
    }

    @Test
    fun test_selectionStatePersistsOnConfigurationChange() {
        onView(withId(R.id.configure_button)).perform(click())
        composeTestRule.onNodeWithText("Rating").performClick()

        onView(withText("Close")).perform(click())
        composeTestRule.activityRule.scenario.recreate()

        onView(withId(R.id.configure_button)).perform(click())
        composeTestRule.onNodeWithText("Unselected Content").assertIsDisplayed()
        composeTestRule.onNodeWithText("Rating").assertIsDisplayed()
    }

    @Test
    fun test_poiClickAndDismissFlow() {
        composeTestRule.activityRule.scenario.onActivity { activity ->
            val poi = PointOfInterest(
                LatLng(-33.865072, 151.1961474),
                "ChIJP3Sa8ziYEmsRUKgyFmh9AQM",
                "Google Sydney",
            )
            activity.onPoiClick(poi)
        }

        onView(withId(R.id.place_details_wrapper)).check(matches(isDisplayed()))
        onView(withId(R.id.loading_indicator_configurable)).check(matches(isDisplayed()))

        registerPlaceLoadIdlingResource()

        onView(withId(R.id.loading_indicator_configurable)).check(matches(not(isDisplayed())))
        onView(withId(R.id.place_details_container)).check(matches(isDisplayed()))
        onView(withId(R.id.dismiss_button)).check(matches(isDisplayed()))

        onView(withId(R.id.dismiss_button)).perform(click())
        onView(withId(R.id.place_details_wrapper)).check(matches(not(isDisplayed())))
    }
}
