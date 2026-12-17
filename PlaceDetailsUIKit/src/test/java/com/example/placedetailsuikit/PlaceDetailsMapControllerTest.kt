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

import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PointOfInterest
import com.google.common.truth.Truth.assertThat
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.createTestMap
import com.google.maps.android.robolectric.shadow
import com.google.maps.android.robolectric.truth.GoogleMapSubject
import com.google.maps.android.robolectric.truth.meters
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Headless JVM Robolectric tests for [PlaceDetailsMapController].
 */
@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class PlaceDetailsMapControllerTest {

    private lateinit var googleMap: GoogleMap
    private val clickedPois = mutableListOf<PointOfInterest>()
    private lateinit var controller: PlaceDetailsMapController

    @Before
    fun setUp() {
        googleMap = createTestMap(width = 300, height = 300)
        clickedPois.clear()
        controller = PlaceDetailsMapController { poi -> clickedPois.add(poi) }
        controller.attachMap(googleMap)
    }

    @Test
    fun attachAndMoveToSydney_centersCameraOnSydneyFallback() {
        assertThat(controller.isAttached()).isTrue()

        controller.moveToSydney()

        GoogleMapSubject.assertThat(googleMap)
            .isCenteredOn(PlaceDetailsMapController.SYDNEY_LAT_LNG, tolerance = 5.meters)
            .hasZoom(PlaceDetailsMapController.DEFAULT_FALLBACK_ZOOM)
    }

    @Test
    fun moveToLocation_centersCameraAtDefaultUserZoom() {
        val boulder = LatLng(40.0150, -105.2705)

        controller.moveToLocation(boulder.latitude, boulder.longitude)

        GoogleMapSubject.assertThat(googleMap)
            .isCenteredOn(boulder, tolerance = 5.meters)
            .hasZoom(PlaceDetailsMapController.DEFAULT_USER_ZOOM)
    }

    @Test
    fun poiClick_forwardsEventToCallback() {
        val operaHouse = LatLng(-33.8568, 151.2153)
        val poi = PointOfInterest(operaHouse, "place_opera_house", "Sydney Opera House")

        googleMap.shadow.clickPoi(poi)

        assertThat(clickedPois).containsExactly(poi)
        controller.focusOnPoi(poi)
        GoogleMapSubject.assertThat(googleMap)
            .isCenteredOn(operaHouse, tolerance = 5.meters)
            .hasZoom(PlaceDetailsMapController.DEFAULT_USER_ZOOM)
    }

    @Test
    fun detach_clearsAttachmentAndIgnoresSubsequentPoiClicks() {
        controller.detach()
        assertThat(controller.isAttached()).isFalse()

        val poi = PointOfInterest(LatLng(0.0, 0.0), "place_zero", "Origin")
        googleMap.shadow.clickPoi(poi)

        assertThat(clickedPois).isEmpty()
    }
}
