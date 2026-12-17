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

import android.Manifest
import android.app.Application
import android.view.View
import androidx.fragment.app.FragmentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.placedetailsuikit.advanced.AdvancedConfigurablePlaceDetailsActivity
import com.example.placedetailsuikit.compact.ConfigurablePlaceDetailsActivity
import com.example.placedetailsuikit.full.FullConfigurablePlaceDetailsActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PointOfInterest
import com.google.android.libraries.places.api.Places
import com.google.common.truth.Truth.assertThat
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.getMapBlocking
import com.google.maps.android.robolectric.requireMapView
import com.google.maps.android.robolectric.shadow
import com.google.maps.android.robolectric.shadows.ShadowSupportMapFragment
import com.google.maps.android.robolectric.truth.GoogleMapSubject
import com.google.maps.android.robolectric.truth.meters
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowLooper
import org.robolectric.util.ReflectionHelpers

/**
 * Robolectric activity integration tests verifying that every Place Details UI Kit activity
 * mounts its `SupportMapFragment` / `MapView`, yields a ready `GoogleMap` via
 * `requireMapView().getMapBlocking()`, and handles POI clicks and dismissal.
 */
@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class PlaceDetailsActivitiesRobolectricTest {

    private fun resolveAttachedGoogleMap(activity: FragmentActivity): GoogleMap {
        val mapView = activity.window.decorView.requireMapView()
        val fragment = activity.supportFragmentManager
            .findFragmentById(R.id.map_fragment) as? SupportMapFragment
        if (fragment != null) {
            val shadowFragment = Shadow.extract<ShadowSupportMapFragment>(fragment)
            val fragmentMap = ReflectionHelpers.getField<GoogleMap?>(shadowFragment, "googleMap")
            if (fragmentMap != null) {
                return fragmentMap
            }
        }
        return mapView.getMapBlocking()
    }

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
    }

    @Test
    fun mainActivity_mountsMapAndHandlesPoiClickAndDismiss() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            ShadowLooper.idleMainLooper()
            scenario.onActivity { activity ->
                val map = resolveAttachedGoogleMap(activity)

                val sydney = PlaceDetailsMapController.SYDNEY_LAT_LNG
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, 13f))
                GoogleMapSubject.assertThat(map)
                    .isCenteredOn(sydney, tolerance = 5.meters)
                    .hasZoom(13f)

                val poi = PointOfInterest(
                    LatLng(-33.865072, 151.1961474),
                    "ChIJP3Sa8ziYEmsRUKgyFmh9AQM",
                    "Google Sydney",
                )
                map.shadow.clickPoi(poi)

                val wrapper = activity.findViewById<View>(R.id.place_details_wrapper)
                assertThat(wrapper.visibility).isEqualTo(View.VISIBLE)

                activity.findViewById<View>(R.id.dismiss_button).performClick()
                assertThat(wrapper.visibility).isEqualTo(View.GONE)
            }
        }
    }

    @Test
    fun configurablePlaceDetailsActivity_mountsMapAndShowsDetailsOnPoiClick() {
        ActivityScenario.launch(ConfigurablePlaceDetailsActivity::class.java).use { scenario ->
            ShadowLooper.idleMainLooper()
            scenario.onActivity { activity ->
                val map = resolveAttachedGoogleMap(activity)
                assertThat(map).isNotNull()

                val poi = PointOfInterest(
                    LatLng(-33.865072, 151.1961474),
                    "ChIJP3Sa8ziYEmsRUKgyFmh9AQM",
                    "Google Sydney",
                )
                map.shadow.clickPoi(poi)

                val wrapper = activity.findViewById<View>(R.id.place_details_wrapper)
                assertThat(wrapper.visibility).isEqualTo(View.VISIBLE)
            }
        }
    }

    @Test
    fun fullConfigurablePlaceDetailsActivity_mountsMapAndRespondsToPoiClick() {
        ActivityScenario.launch(FullConfigurablePlaceDetailsActivity::class.java).use { scenario ->
            ShadowLooper.idleMainLooper()
            scenario.onActivity { activity ->
                val map = resolveAttachedGoogleMap(activity)
                assertThat(map).isNotNull()

                val poi = PointOfInterest(
                    LatLng(-33.865072, 151.1961474),
                    "ChIJP3Sa8ziYEmsRUKgyFmh9AQM",
                    "Google Sydney",
                )
                map.shadow.clickPoi(poi)

                val wrapper = activity.findViewById<View>(R.id.place_details_wrapper)
                assertThat(wrapper.visibility).isEqualTo(View.VISIBLE)
            }
        }
    }

    @Test
    fun advancedConfigurablePlaceDetailsActivity_mountsMapAndRespondsToPoiClick() {
        ActivityScenario.launch(AdvancedConfigurablePlaceDetailsActivity::class.java).use { scenario ->
            ShadowLooper.idleMainLooper()
            scenario.onActivity { activity ->
                val map = resolveAttachedGoogleMap(activity)
                assertThat(map).isNotNull()

                val poi = PointOfInterest(
                    LatLng(-33.865072, 151.1961474),
                    "ChIJP3Sa8ziYEmsRUKgyFmh9AQM",
                    "Google Sydney",
                )
                map.shadow.clickPoi(poi)

                val wrapper = activity.findViewById<View>(R.id.place_details_wrapper)
                assertThat(wrapper.visibility).isEqualTo(View.VISIBLE)
            }
        }
    }
}
