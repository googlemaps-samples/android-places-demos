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
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.placedetailscompose.repository.LocationSource
import com.example.placedetailscompose.ui.theme.PlaceDetailsComposeTheme
import com.example.placedetailscompose.viewmodels.MapViewModel
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.TileOverlay
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.clickMap
import com.google.maps.android.robolectric.getMapBlocking
import com.google.maps.android.robolectric.requireMapView
import com.google.maps.android.testing.golden.GoldenTileStrategy
import com.google.maps.android.testing.golden.assertMatchesGoldenBlocking
import com.google.maps.android.testing.golden.rememberGoldenTileProvider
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
import java.io.File

/**
 * Deterministic offline golden screenshot regression tests for [MapScreen] using
 * `rememberGoldenTileProvider()` over `MapType.NONE`.
 *
 * Record baselines with `./gradlew :PlaceDetailsCompose:testDebugUnitTest -Dmaps.golden.record=true`.
 */
@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class MapScreenGoldenTest {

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

    private fun mountGoldenMap(strategy: GoldenTileStrategy) {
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
                    mapOverlayContent = {
                        val tileProvider = rememberGoldenTileProvider(strategy = strategy)
                        TileOverlay(
                            tileProvider = tileProvider,
                            fadeIn = false,
                            zIndex = -1000f,
                        )
                    },
                )
            }
        }
        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()
    }

    private fun goldenFile(fileName: String): File {
        val moduleRelative = File("src/test/resources/goldens/$fileName")
        val rootRelative = File("PlaceDetailsCompose/src/test/resources/goldens/$fileName")
        return if (File("PlaceDetailsCompose").isDirectory) rootRelative else moduleRelative
    }

    @Test
    fun mapScreen_initialState_matchesGolden() {
        mountGoldenMap(GoldenTileStrategy.CoordinateGrid())
        val map = composeTestRule.activity.window.decorView.requireMapView().getMapBlocking()

        val golden = goldenFile("map_screen_initial.png")
        map.assertMatchesGoldenBlocking(golden, outputDir = golden.parentFile)
    }

    @Test
    fun mapScreen_coordinateModeSelection_matchesGolden() {
        mountGoldenMap(GoldenTileStrategy.SolidColorHash())
        val map = composeTestRule.activity.window.decorView.requireMapView().getMapBlocking()

        viewModel.onToggleCoordinateMode(true)
        map.clickMap(LatLng(40.0150, -105.2705))
        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        val golden = goldenFile("map_screen_coordinate_circle.png")
        map.assertMatchesGoldenBlocking(golden, outputDir = golden.parentFile)
    }
}
