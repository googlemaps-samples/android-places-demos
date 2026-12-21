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

package com.example.placedetailscompose.ui.map

import android.Manifest
import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.placedetailscompose.MainActivity
import com.example.placedetailscompose.repository.LocationSource
import com.example.placedetailscompose.ui.theme.PlaceDetailsComposeTheme
import com.example.placedetailscompose.viewmodels.MapViewModel
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.common.truth.Truth.assertThat
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.clickMap
import com.google.maps.android.robolectric.getMapBlocking
import com.google.maps.android.robolectric.requireMapView
import com.google.maps.android.robolectric.simulateUserCameraMove
import com.google.maps.android.robolectric.truth.GoogleMapSubject
import com.google.maps.android.robolectric.truth.meters
import com.google.maps.android.withSphericalOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * Robolectric integration tests for [MapScreen] and [MainActivity] verifying the real
 * Compose `GoogleMap` view hierarchy, coordinate-mode selection, spherical offset camera target,
 * `Circle` overlay rendering, and `REASON_GESTURE` camera movement.
 */
@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class MapScreenIntegrationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var viewModel: MapViewModel

    @Before
    fun setUp() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        )
        if (!Places.isInitialized()) {
            Places.initializeWithNewPlacesApiEnabled(app, "test_api_key")
        }
        viewModel = MapViewModel(object : LocationSource {
            override fun getDeviceLocation(): Flow<LatLng> = emptyFlow()
        })
    }

    private fun mountMapScreen() {
        composeTestRule.setContent {
            PlaceDetailsComposeTheme {
                MapScreen(
                    viewModel = viewModel,
                    mapProperties = MapProperties(
                        isMyLocationEnabled = false,
                        mapType = MapType.NONE,
                    ),
                    mapUiSettings = MapUiSettings(
                        myLocationButtonEnabled = false,
                        zoomControlsEnabled = false,
                    ),
                )
            }
        }
        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()
    }

    @Test
    fun mapScreen_rendersGoogleMapWithInitialCamera() {
        mountMapScreen()

        composeTestRule.onNodeWithTag("google_map").assertExists().assertIsDisplayed()

        val map = composeTestRule.activity.window.decorView.requireMapView().getMapBlocking()
        GoogleMapSubject.assertThat(map)
            .isCenteredOn(viewModel.sydney, tolerance = 10.meters)
            .hasZoom(13f)
    }

    @Test
    fun mapScreen_coordinateModeClick_addsCircleAndOffsetsCamera() {
        mountMapScreen()
        val map = composeTestRule.activity.window.decorView.requireMapView().getMapBlocking()

        val clickedPoint = LatLng(40.0150, -105.2705)
        viewModel.onToggleCoordinateMode(true)
        map.clickMap(clickedPoint)

        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        val expectedFocalPoint = clickedPoint.withSphericalOffset(300.0, 180.0)
        GoogleMapSubject.assertThat(map)
            .hasCircleCount(1)
            .isCenteredOn(expectedFocalPoint, tolerance = 25.meters)
            .hasZoom(15f)
        GoogleMapSubject.assertThat(map).firstCircle()
            .isCenteredOn(clickedPoint, tolerance = 1.meters)
            .hasRadius(75.0)
    }

    @Test
    fun mapScreen_simulateUserCameraMove_updatesCameraWithGestureReason() {
        mountMapScreen()
        val map = composeTestRule.activity.window.decorView.requireMapView().getMapBlocking()

        val reasons = mutableListOf<Int>()
        map.setOnCameraMoveStartedListener { reason -> reasons.add(reason) }

        val target = LatLng(37.7749, -122.4194)
        map.simulateUserCameraMove(target, 14f)

        assertThat(reasons).contains(GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE)
        GoogleMapSubject.assertThat(map)
            .isCenteredOn(target, tolerance = 5.meters)
            .hasZoom(14f)
    }

    @Test
    fun mainActivity_launchesAndMountsGoogleMap() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            ShadowLooper.idleMainLooper()
            scenario.onActivity { activity ->
                val mapView = activity.window.decorView.requireMapView()
                val map = mapView.getMapBlocking()
                GoogleMapSubject.assertThat(map)
                    .isCenteredOn(viewModel.sydney, tolerance = 10.meters)
                    .hasZoom(13f)
            }
        }
    }
}
