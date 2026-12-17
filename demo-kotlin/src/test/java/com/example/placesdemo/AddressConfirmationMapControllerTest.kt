/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.placesdemo

import android.Manifest
import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.common.truth.Truth.assertThat
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.createTestMap
import com.google.maps.android.robolectric.truth.GoogleMapSubject
import com.google.maps.android.robolectric.truth.meters
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Headless JVM Robolectric tests for [AddressConfirmationMapController].
 */
@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class AddressConfirmationMapControllerTest {

    private lateinit var googleMap: GoogleMap
    private lateinit var controller: AddressConfirmationMapController

    @Before
    fun setUp() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        googleMap = createTestMap(width = 300, height = 300)
        controller = AddressConfirmationMapController()
    }

    @Test
    fun attachMap_appliesStyleCentersCameraAndAddsSingleMarker() {
        val mountainView = LatLng(37.4220, -122.0841)
        val style = MapStyleOptions("[{\"featureType\":\"poi\",\"stylers\":[{\"visibility\":\"off\"}]}]")

        val styled = controller.attachMap(googleMap, mountainView, style)

        assertThat(styled).isTrue()
        assertThat(controller.currentCoordinates).isEqualTo(mountainView)
        GoogleMapSubject.assertThat(googleMap)
            .isCenteredOn(mountainView, tolerance = 5.meters)
            .hasZoom(AddressConfirmationMapController.DEFAULT_ZOOM)
            .hasMarkerCount(1)
            .hasMapStyle(style)
        GoogleMapSubject.assertThat(googleMap)
            .hasMarkerNear(mountainView, tolerance = 1.meters)
    }

    @Test
    fun updateLocation_movesExistingMarkerAndCameraWithoutDuplicating() {
        val start = LatLng(37.4220, -122.0841)
        val updated = LatLng(40.0150, -105.2705)
        controller.attachMap(googleMap, start)

        controller.updateLocation(updated)

        assertThat(controller.currentCoordinates).isEqualTo(updated)
        GoogleMapSubject.assertThat(googleMap)
            .isCenteredOn(updated, tolerance = 5.meters)
            .hasZoom(AddressConfirmationMapController.DEFAULT_ZOOM)
            .hasMarkerCount(1)
            .hasMarkerNear(updated, tolerance = 1.meters)
    }

    @Test
    fun setMyLocationEnabledAndDetach_appliesPendingStateAndClearsRefs() {
        // Verify setting My Location before map attachment is applied once attachMap runs.
        controller.setMyLocationEnabled(true)
        controller.attachMap(googleMap, LatLng(-33.8688, 151.2093))
        assertThat(googleMap.isMyLocationEnabled).isTrue()

        controller.setMyLocationEnabled(false)
        assertThat(googleMap.isMyLocationEnabled).isFalse()

        controller.detach()
        assertThat(controller.map).isNull()
        assertThat(controller.marker).isNull()
    }
}
