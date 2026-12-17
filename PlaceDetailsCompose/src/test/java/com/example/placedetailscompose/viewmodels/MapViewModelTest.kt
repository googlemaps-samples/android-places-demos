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

package com.example.placedetailscompose.viewmodels

import com.example.placedetailscompose.repository.LocationSource
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PointOfInterest
import com.google.android.libraries.places.compose.AdvancedPlaceDetailsCompactContent
import com.google.android.libraries.places.widget.PlaceDetailsFragment
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

/**
 * Pure-JVM unit tests for [MapViewModel] using a fake [LocationSource].
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MapViewModelTest {

    private class FakeLocationSource : LocationSource {
        val emissions = MutableSharedFlow<LatLng>(replay = 1)
        override fun getDeviceLocation(): Flow<LatLng> = emissions
    }

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var locationSource: FakeLocationSource
    private lateinit var viewModel: MapViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        locationSource = FakeLocationSource()
        viewModel = MapViewModel(locationSource)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun deviceLocation_waitsForPermissionThenEmitsUpdates() = runTest(testDispatcher) {
        val collected = mutableListOf<LatLng?>()
        val job = backgroundScope.launch(testDispatcher) {
            viewModel.deviceLocation.collect { collected.add(it) }
        }

        val boulder = LatLng(40.0150, -105.2705)
        locationSource.emissions.emit(boulder)
        assertThat(viewModel.deviceLocation.value).isNull()

        viewModel.onPermissionGranted()
        assertThat(viewModel.deviceLocation.value).isEqualTo(boulder)
        assertThat(collected).containsExactly(null, boulder).inOrder()
        job.cancel()
    }

    @Test
    fun mapFollowingState_togglesOnDragAndMyLocationClick() {
        assertThat(viewModel.isMapFollowingUser.value).isTrue()

        viewModel.onMapDragged()
        assertThat(viewModel.isMapFollowingUser.value).isFalse()

        viewModel.onMyLocationClicked()
        assertThat(viewModel.isMapFollowingUser.value).isTrue()
    }

    @Test
    fun onPoiClicked_selectsPlaceWithIdLocationAndName() {
        val poiLatLng = LatLng(40.0176, -105.2797)
        val poi = PointOfInterest(poiLatLng, "place_pearl", "Pearl Street Mall")

        viewModel.onPoiClicked(poi)

        val selected = viewModel.selectedPlace.value
        assertThat(selected).isNotNull()
        assertThat(selected!!.id).isEqualTo("place_pearl")
        assertThat(selected.location).isEqualTo(poiLatLng)
        assertThat(selected.displayName).isEqualTo("Pearl Street Mall")
    }

    @Test
    fun onMapClicked_onlySelectsCoordinatesWhenCoordinateModeEnabled() {
        val target = LatLng(-33.8688, 151.2093)

        viewModel.onMapClicked(target)
        assertThat(viewModel.selectedPlace.value).isNull()

        viewModel.onToggleCoordinateMode(true)
        viewModel.onMapClicked(target)

        val selected = viewModel.selectedPlace.value
        assertThat(selected).isNotNull()
        assertThat(selected!!.id).isNull()
        assertThat(selected.location).isEqualTo(target)
    }

    @Test
    fun toggleCoordinateModeAndDismiss_resetSelectionAndAnimationFlag() {
        viewModel.onPoiClicked(PointOfInterest(LatLng(0.0, 0.0), "id_1", "Origin"))
        viewModel.onAnimateToPlaceFinish()
        assertThat(viewModel.hasAnimatedToPlace.value).isTrue()

        viewModel.onToggleCoordinateMode(true)
        assertThat(viewModel.isCoordinateMode.value).isTrue()
        assertThat(viewModel.selectedPlace.value).isNull()
        assertThat(viewModel.hasAnimatedToPlace.value).isFalse()

        viewModel.onMapClicked(LatLng(10.0, 20.0))
        viewModel.onAnimateToPlaceFinish()
        viewModel.onDismissPlace()
        assertThat(viewModel.selectedPlace.value).isNull()
        assertThat(viewModel.hasAnimatedToPlace.value).isFalse()
    }

    @Test
    fun contentSelectionUpdates_updateStateFlows() {
        val compactSubset = AdvancedPlaceDetailsCompactContent.entries.take(2)
        viewModel.updateCompactContent(compactSubset)
        assertThat(viewModel.selectedCompactContent.value).isEqualTo(compactSubset)

        val fullSubset = listOf(
            PlaceDetailsFragment.Content.MEDIA,
            PlaceDetailsFragment.Content.ADDRESS,
        )
        viewModel.updateFullContent(fullSubset)
        assertThat(viewModel.selectedFullContent.value).isEqualTo(fullSubset)
    }
}
