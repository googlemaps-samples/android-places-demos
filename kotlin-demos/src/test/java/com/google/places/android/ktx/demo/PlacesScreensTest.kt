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

package com.google.places.android.ktx.demo

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.common.truth.Truth.assertThat
import com.google.places.android.ktx.demo.ui.DemoTheme
import io.mockk.mockk
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Robolectric Jetpack Compose UI tests for [DemoListScreen], [PlacesSearchScreen],
 * [PlacesPhotoScreen], and [PlacesTextAndNearbySearchScreen].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlacesScreensTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun demoListScreen_displaysDemosAndInvokesSelectionCallback() {
        var selected: Demo? = null
        composeTestRule.setContent {
            DemoTheme {
                DemoListScreen(onDemoSelected = { selected = it })
            }
        }

        composeTestRule.onNodeWithText("Places KTX Demo").assertIsDisplayed()
        composeTestRule.onNodeWithText("Places Search Demo").performClick()

        assertThat(selected).isEqualTo(Demo.PLACES_SEARCH_DEMO)
    }

    @Test
    fun placesSearchScreen_rendersIdlePromptAndUpdatesQuery() {
        val viewModel = PlacesSearchViewModel(mockk<PlacesClient>(relaxed = true))
        var backPressed = false

        composeTestRule.setContent {
            DemoTheme {
                PlacesSearchScreen(
                    viewModel = viewModel,
                    onBackPressed = { backPressed = true },
                )
            }
        }

        composeTestRule.onNodeWithText("Search Places").assertIsDisplayed()
        composeTestRule.onNodeWithText("Start typing to search...").assertIsDisplayed()
        composeTestRule.onNodeWithText("Search for a place...").performTextInput("Coffee")
        assertThat(backPressed).isFalse()
    }

    @Test
    fun placesPhotoScreen_displaysSearchNearbyHeroCard() {
        val viewModel = PlacesPhotoViewModel(mockk<PlacesClient>(relaxed = true))

        composeTestRule.setContent {
            DemoTheme {
                PlacesPhotoScreen(
                    viewModel = viewModel,
                    onBackPressed = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Need Nearby Places?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Search Near Googleplex").assertIsDisplayed()
    }

    @Test
    fun placesTextAndNearbySearchScreen_displaysPlacesAndInvokesSearchCallbacks() {
        val samplePlace = Place.builder()
            .setId("sydney_1")
            .setDisplayName("Sydney Opera House")
            .setFormattedAddress("Bennelong Point, Sydney")
            .build()
        val uiState = TextAndNearbySearchUiState(
            places = listOf(samplePlace),
            selectedPlace = null,
            isOpenStatus = null,
        )
        var textSearchCalled = false
        var nearbySearchCalled = false

        composeTestRule.setContent {
            DemoTheme {
                PlacesTextAndNearbySearchScreen(
                    uiState = uiState,
                    onSearchByText = { _, _, _ -> textSearchCalled = true },
                    onSearchNearby = { _ -> nearbySearchCalled = true },
                    onPlaceSelected = {},
                    onBackPressed = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Sydney Opera House").assertIsDisplayed()
        composeTestRule.onNodeWithText("awaitSearchByText").performClick()
        composeTestRule.onNodeWithText("awaitSearchNearby").performClick()

        assertThat(textSearchCalled).isTrue()
        assertThat(nearbySearchCalled).isTrue()
    }
}
