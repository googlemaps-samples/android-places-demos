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

import android.text.SpannableString
import com.google.android.libraries.places.api.model.AutocompletePrediction
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FetchPlaceResponse
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsResponse
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.android.libraries.places.api.net.kotlin.awaitFetchPlace
import com.google.android.libraries.places.api.net.kotlin.awaitFindAutocompletePredictions
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkStatic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Unit tests for [PlacesSearchViewModel] covering query debouncing, autocomplete prediction
 * emission, error handling, and prediction click detail fetching.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlacesSearchViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var placesClient: PlacesClient
    private lateinit var viewModel: PlacesSearchViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkStatic("com.google.android.libraries.places.api.net.kotlin.PlacesClientKt")
        placesClient = mockk(relaxed = true)
        viewModel = PlacesSearchViewModel(placesClient)
    }

    @After
    fun tearDown() {
        unmockkStatic("com.google.android.libraries.places.api.net.kotlin.PlacesClientKt")
        Dispatchers.resetMain()
    }

    @Test
    fun searchEvents_blankQueryEmitsIdleWithoutNetworkCall() = runTest(testDispatcher) {
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.searchEvents.collect {}
        }

        viewModel.onSearchQueryChanged("   ")
        advanceTimeBy(400)
        runCurrent()

        assertThat(viewModel.searchEvents.value).isEqualTo(PlacesSearchEventIdle)
        coVerify(exactly = 0) { placesClient.awaitFindAutocompletePredictions(any()) }
        job.cancel()
    }

    @Test
    fun searchEvents_debouncesQueryAndEmitsFoundPredictions() = runTest(testDispatcher) {
        val prediction = mockk<AutocompletePrediction>(relaxed = true) {
            every { placeId } returns "place_sf"
            every { getPrimaryText(any()) } returns SpannableString("Ferry Building")
        }
        val requestSlot = slot<FindAutocompletePredictionsRequest.Builder.() -> Unit>()
        coEvery {
            placesClient.awaitFindAutocompletePredictions(capture(requestSlot))
        } returns FindAutocompletePredictionsResponse.newInstance(listOf(prediction))

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.searchEvents.collect {}
        }

        viewModel.onSearchQueryChanged("Ferry")
        advanceTimeBy(299)
        runCurrent()
        assertThat(viewModel.searchEvents.value).isEqualTo(PlacesSearchEventIdle)
        coVerify(exactly = 0) { placesClient.awaitFindAutocompletePredictions(any()) }

        advanceTimeBy(1)
        runCurrent()

        val event = viewModel.searchEvents.value
        assertThat(event).isInstanceOf(PlacesSearchEventFound::class.java)
        assertThat((event as PlacesSearchEventFound).places).containsExactly(prediction)
        val builtRequest = FindAutocompletePredictionsRequest.builder()
            .apply(requestSlot.captured)
            .build()
        assertThat(builtRequest.query).isEqualTo("Ferry")
        assertThat(builtRequest.countries).containsExactly("US")
        assertThat(builtRequest.sessionToken).isNotNull()
        job.cancel()
    }

    @Test
    fun searchEvents_whenClientThrows_emitsErrorEvent() = runTest(testDispatcher) {
        val expectedError = IllegalStateException("Network unavailable")
        coEvery { placesClient.awaitFindAutocompletePredictions(any()) } throws expectedError

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.searchEvents.collect {}
        }

        viewModel.onSearchQueryChanged("Boulder")
        advanceTimeBy(350)
        runCurrent()

        val event = viewModel.searchEvents.value
        assertThat(event).isInstanceOf(PlacesSearchEventError::class.java)
        assertThat((event as PlacesSearchEventError).exception).isEqualTo(expectedError)
        job.cancel()
    }

    @Test
    fun onAutocompletePredictionClicked_setsAndClearsTransientErrorOnFailure() = runTest(testDispatcher) {
        val prediction = mockk<AutocompletePrediction>(relaxed = true) {
            every { placeId } returns "place_err"
            every { getPrimaryText(any()) } returns SpannableString("Broken Place")
        }
        coEvery {
            placesClient.awaitFetchPlace(placeId = "place_err", placeFields = any(), actions = any())
        } throws RuntimeException("Quota exceeded")

        viewModel.onAutocompletePredictionClicked(prediction)
        runCurrent()

        assertThat(viewModel.transientError.value).isEqualTo("Failed to fetch details for Broken Place")

        viewModel.clearTransientError()
        assertThat(viewModel.transientError.value).isNull()
    }

    @Test
    fun onAutocompletePredictionClicked_fetchesPlaceDetailsOnSuccess() = runTest(testDispatcher) {
        val prediction = mockk<AutocompletePrediction>(relaxed = true) {
            every { placeId } returns "place_ok"
        }
        val place = Place.builder().setId("place_ok").setDisplayName("Coit Tower").build()
        val fieldsSlot = slot<List<Place.Field>>()
        val actionsSlot = slot<FetchPlaceRequest.Builder.() -> Unit>()
        coEvery {
            placesClient.awaitFetchPlace(
                placeId = "place_ok",
                placeFields = capture(fieldsSlot),
                actions = capture(actionsSlot),
            )
        } returns FetchPlaceResponse.newInstance(place)

        viewModel.onAutocompletePredictionClicked(prediction)
        runCurrent()

        assertThat(viewModel.transientError.value).isNull()
        assertThat(fieldsSlot.captured).containsExactly(
            Place.Field.DISPLAY_NAME,
            Place.Field.FORMATTED_ADDRESS,
            Place.Field.LOCATION,
            Place.Field.BUSINESS_STATUS,
        )
        coVerify(exactly = 1) {
            placesClient.awaitFetchPlace(placeId = "place_ok", placeFields = any(), actions = any())
        }
    }
}
