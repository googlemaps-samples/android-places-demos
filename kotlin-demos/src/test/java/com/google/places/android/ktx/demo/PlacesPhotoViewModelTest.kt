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

import android.net.Uri
import com.google.android.libraries.places.api.model.AutocompletePrediction
import com.google.android.libraries.places.api.model.PhotoMetadata
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FetchPlaceResponse
import com.google.android.libraries.places.api.net.FetchResolvedPhotoUriResponse
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsResponse
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.android.libraries.places.api.net.SearchNearbyRequest
import com.google.android.libraries.places.api.net.SearchNearbyResponse
import com.google.android.libraries.places.api.net.kotlin.awaitFetchPlace
import com.google.android.libraries.places.api.net.kotlin.awaitFetchResolvedPhotoUri
import com.google.android.libraries.places.api.net.kotlin.awaitFindAutocompletePredictions
import com.google.android.libraries.places.api.net.kotlin.awaitSearchNearby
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
 * Unit tests for [PlacesPhotoViewModel] verifying autocomplete search, photo metadata resolution,
 * and nearby search photo loading.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlacesPhotoViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var placesClient: PlacesClient
    private lateinit var viewModel: PlacesPhotoViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkStatic("com.google.android.libraries.places.api.net.kotlin.PlacesClientKt")
        placesClient = mockk(relaxed = true)
        viewModel = PlacesPhotoViewModel(placesClient)
    }

    @After
    fun tearDown() {
        unmockkStatic("com.google.android.libraries.places.api.net.kotlin.PlacesClientKt")
        Dispatchers.resetMain()
    }

    @Test
    fun searchResults_emitsPredictionsAfterDebounce() = runTest(testDispatcher) {
        val prediction = mockk<AutocompletePrediction>(relaxed = true) {
            every { placeId } returns "photo_place_1"
        }
        val requestSlot = slot<FindAutocompletePredictionsRequest.Builder.() -> Unit>()
        coEvery {
            placesClient.awaitFindAutocompletePredictions(capture(requestSlot))
        } returns FindAutocompletePredictionsResponse.newInstance(listOf(prediction))

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.searchResults.collect {}
        }

        viewModel.onSearchQueryChanged("Golden Gate")
        advanceTimeBy(299)
        runCurrent()
        assertThat(viewModel.searchResults.value).isEqualTo(PhotoDemoEventIdle)
        coVerify(exactly = 0) { placesClient.awaitFindAutocompletePredictions(any()) }

        advanceTimeBy(1)
        runCurrent()

        val result = viewModel.searchResults.value
        assertThat(result).isInstanceOf(PhotoDemoEventResults::class.java)
        assertThat((result as PhotoDemoEventResults).predictions).containsExactly(prediction)
        val builtRequest = FindAutocompletePredictionsRequest.builder()
            .apply(requestSlot.captured)
            .build()
        assertThat(builtRequest.query).isEqualTo("Golden Gate")
        assertThat(builtRequest.sessionToken).isNotNull()
        job.cancel()
    }

    @Test
    fun onPredictionClicked_resolvesPhotoUriWhenMetadataPresent() = runTest(testDispatcher) {
        val prediction = mockk<AutocompletePrediction>(relaxed = true) {
            every { placeId } returns "place_with_photo"
        }
        val metadata = mockk<PhotoMetadata>(relaxed = true)

        @Suppress("DEPRECATION")
        val place = Place.builder()
            .setId("place_with_photo")
            .setPhotoMetadatas(listOf(metadata))
            .build()
        val expectedUri = Uri.parse("https://example.com/photo.jpg")
        val photoResponse = mockk<FetchResolvedPhotoUriResponse> {
            every { uri } returns expectedUri
        }

        val fieldsSlot = slot<List<Place.Field>>()
        val actionsSlot = slot<FetchPlaceRequest.Builder.() -> Unit>()
        coEvery {
            placesClient.awaitFetchPlace(
                placeId = "place_with_photo",
                placeFields = capture(fieldsSlot),
                actions = capture(actionsSlot),
            )
        } returns FetchPlaceResponse.newInstance(place)
        coEvery {
            placesClient.awaitFetchResolvedPhotoUri(metadata, any())
        } returns photoResponse

        viewModel.onPredictionClicked(prediction)
        runCurrent()

        val state = viewModel.photoState.value
        assertThat(state.isLoading).isFalse()
        assertThat(state.error).isNull()
        assertThat(state.uri).isEqualTo(expectedUri)
        assertThat(fieldsSlot.captured).containsExactly(Place.Field.PHOTO_METADATAS)
    }

    @Test
    fun onPredictionClicked_setsErrorWhenNoPhotoMetadata() = runTest(testDispatcher) {
        val prediction = mockk<AutocompletePrediction>(relaxed = true) {
            every { placeId } returns "place_no_photo"
        }
        val place = Place.builder().setId("place_no_photo").build()
        coEvery {
            placesClient.awaitFetchPlace(placeId = "place_no_photo", placeFields = any(), actions = any())
        } returns FetchPlaceResponse.newInstance(place)

        viewModel.onPredictionClicked(prediction)
        runCurrent()

        val state = viewModel.photoState.value
        assertThat(state.isLoading).isFalse()
        assertThat(state.uri).isNull()
        assertThat(state.error).isEqualTo("No photo metadata found for this place.")
    }

    @Test
    fun searchNearby_resolvesFirstPlacePhotoUri() = runTest(testDispatcher) {
        val metadata = mockk<PhotoMetadata>(relaxed = true)

        @Suppress("DEPRECATION")
        val place = Place.builder()
            .setId("nearby_photo_place")
            .setPhotoMetadatas(listOf(metadata))
            .build()
        val expectedUri = Uri.parse("https://example.com/nearby.jpg")
        val photoResponse = mockk<FetchResolvedPhotoUriResponse> {
            every { uri } returns expectedUri
        }

        val fieldsSlot = slot<List<Place.Field>>()
        coEvery {
            placesClient.awaitSearchNearby(
                locationRestriction = any(),
                placeFields = capture(fieldsSlot),
                actions = any(),
            )
        } returns SearchNearbyResponse.newInstance(listOf(place))
        coEvery {
            placesClient.awaitFetchResolvedPhotoUri(metadata, any())
        } returns photoResponse

        viewModel.searchNearby()
        runCurrent()

        val state = viewModel.photoState.value
        assertThat(state.isLoading).isFalse()
        assertThat(state.error).isNull()
        assertThat(state.uri).isEqualTo(expectedUri)
        assertThat(fieldsSlot.captured).containsExactly(Place.Field.ID, Place.Field.PHOTO_METADATAS)
    }
}
