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
package com.example.placedetailsuikit.compact

import android.Manifest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.espresso.IdlingRegistry
import androidx.test.espresso.action.ViewActions
import androidx.test.espresso.assertion.ViewAssertions
import androidx.test.espresso.matcher.ViewMatchers
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import com.example.placedetailsuikit.PlaceDetailsLoadingIdlingResource
import com.example.placedetailsuikit.R
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PointOfInterest
import org.hamcrest.CoreMatchers
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented tests for [ConfigurablePlaceDetailsActivity].
 * These tests verify the UI behavior related to the configuration dialog and state restoration.
 */
@RunWith(AndroidJUnit4::class)
class ConfigurablePlaceDetailsActivityInstrumentedTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ConfigurablePlaceDetailsActivity>()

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
            resource = PlaceDetailsLoadingIdlingResource("ConfigurablePlaceLoad") {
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
        Espresso.onView(ViewMatchers.withId(R.id.configure_button)).perform(ViewActions.click())

        composeTestRule.onNodeWithText("Selected Content").assertIsDisplayed()
        composeTestRule.onNodeWithText("Unselected Content").assertIsDisplayed()
        composeTestRule.onNodeWithText("Rating").assertIsDisplayed()

        Espresso.onView(ViewMatchers.withText("Close")).perform(ViewActions.click())
        composeTestRule.onNodeWithText("Selected Content").assertDoesNotExist()
    }

    @Test
    fun test_selectionStatePersistsOnConfigurationChange() {
        Espresso.onView(ViewMatchers.withId(R.id.configure_button)).perform(ViewActions.click())
        composeTestRule.onNodeWithText("Rating").performClick()
        composeTestRule.onNodeWithText("Rating").assertIsDisplayed()

        Espresso.onView(ViewMatchers.withText("Close")).perform(ViewActions.click())
        composeTestRule.activityRule.scenario.recreate()

        Espresso.onView(ViewMatchers.withId(R.id.configure_button)).perform(ViewActions.click())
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

        Espresso.onView(ViewMatchers.withId(R.id.place_details_wrapper))
            .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
        Espresso.onView(ViewMatchers.withId(R.id.loading_indicator_configurable))
            .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))

        registerPlaceLoadIdlingResource()

        Espresso.onView(ViewMatchers.withId(R.id.loading_indicator_configurable))
            .check(ViewAssertions.matches(CoreMatchers.not(ViewMatchers.isDisplayed())))
        Espresso.onView(ViewMatchers.withId(R.id.place_details_container))
            .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
        Espresso.onView(ViewMatchers.withId(R.id.dismiss_button))
            .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))

        Espresso.onView(ViewMatchers.withId(R.id.dismiss_button)).perform(ViewActions.click())

        Espresso.onView(ViewMatchers.withId(R.id.place_details_wrapper))
            .check(ViewAssertions.matches(CoreMatchers.not(ViewMatchers.isDisplayed())))
    }
}
