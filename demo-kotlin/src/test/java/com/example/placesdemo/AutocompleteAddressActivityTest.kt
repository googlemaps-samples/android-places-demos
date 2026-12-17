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

import android.widget.EditText
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.AddressComponent
import com.google.android.libraries.places.api.model.AddressComponents
import com.google.android.libraries.places.api.model.Place
import com.google.common.truth.Truth.assertThat
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.findMapView
import com.google.maps.android.robolectric.getMapBlocking
import com.google.maps.android.robolectric.shadows.ShadowSupportMapFragment
import com.google.maps.android.robolectric.truth.GoogleMapSubject
import com.google.maps.android.robolectric.truth.meters
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowLooper
import org.robolectric.util.ReflectionHelpers

/**
 * Robolectric integration tests for [AutocompleteAddressActivity] verifying address form
 * population and confirmation `SupportMapFragment` camera/marker state.
 */
@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class AutocompleteAddressActivityTest {

    @Before
    fun setUp() {
        if (!Places.isInitialized()) {
            Places.initializeWithNewPlacesApiEnabled(
                ApplicationProvider.getApplicationContext(),
                "fake_api_key",
            )
        }
    }

    @Test
    fun fillInAddress_populatesFormFieldsAndShowsConfirmationMap() {
        val location = LatLng(37.4220, -122.0841)
        val components = AddressComponents.newInstance(
            listOf(
                AddressComponent.builder("1600", listOf("street_number")).build(),
                AddressComponent.builder("Amphitheatre Pkwy", listOf("route")).build(),
                AddressComponent.builder("Mountain View", listOf("locality")).build(),
                AddressComponent.builder("CA", listOf("administrative_area_level_1")).build(),
                AddressComponent.builder("94043", listOf("postal_code")).build(),
                AddressComponent.builder("1351", listOf("postal_code_suffix")).build(),
                AddressComponent.builder("United States", listOf("country")).build(),
            ),
        )
        val place = Place.builder()
            .setLocation(location)
            .setAddressComponents(components)
            .build()

        ActivityScenario.launch(AutocompleteAddressActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.fillInAddress(place)
                activity.supportFragmentManager.executePendingTransactions()
                ShadowLooper.idleMainLooper()

                assertThat(activity.findViewById<EditText>(R.id.autocomplete_address1).text.toString())
                    .isEqualTo("1600 Amphitheatre Pkwy")
                assertThat(activity.findViewById<EditText>(R.id.autocomplete_city).text.toString())
                    .isEqualTo("Mountain View")
                assertThat(activity.findViewById<EditText>(R.id.autocomplete_state).text.toString())
                    .isEqualTo("CA")
                assertThat(activity.findViewById<EditText>(R.id.autocomplete_postal).text.toString())
                    .isEqualTo("94043-1351")
                assertThat(activity.findViewById<EditText>(R.id.autocomplete_country).text.toString())
                    .isEqualTo("United States")

                assertThat(activity.window.decorView.findMapView()).isNotNull()
                val mapFragment =
                    activity.supportFragmentManager.findFragmentByTag("MAP") as SupportMapFragment
                val shadowFragment = Shadow.extract<ShadowSupportMapFragment>(mapFragment)
                val map = ReflectionHelpers.getField<com.google.android.gms.maps.GoogleMap?>(
                    shadowFragment,
                    "googleMap",
                ) ?: mapFragment.getMapBlocking()

                GoogleMapSubject.assertThat(map)
                    .isCenteredOn(location, tolerance = 5.meters)
                    .hasZoom(AddressConfirmationMapController.DEFAULT_ZOOM)
                    .hasMarkerCount(1)
                    .hasMarkerNear(location, tolerance = 1.meters)
            }
        }
    }
}
