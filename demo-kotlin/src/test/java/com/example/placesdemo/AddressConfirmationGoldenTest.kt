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

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.createTestMap
import com.google.maps.android.testing.golden.GoldenTileStrategy
import com.google.maps.android.testing.golden.assertMatchesGoldenBlocking
import com.google.maps.android.testing.golden.enableGoldenTesting
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Deterministic offline golden screenshot tests for [AddressConfirmationMapController].
 *
 * Record baselines with `./gradlew :demo-kotlin:testDebugUnitTest -Dmaps.golden.record=true`.
 */
@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class AddressConfirmationGoldenTest {

    private fun goldenFile(fileName: String): File {
        val moduleRelative = File("src/test/resources/goldens/$fileName")
        val rootRelative = File("demo-kotlin/src/test/resources/goldens/$fileName")
        return if (File("demo-kotlin").isDirectory) rootRelative else moduleRelative
    }

    @Test
    fun attachMap_initialAddressMarker_matchesGolden() {
        val googleMap = createTestMap(width = 300, height = 300)
        googleMap.enableGoldenTesting(strategy = GoldenTileStrategy.CoordinateGrid())

        val controller = AddressConfirmationMapController()
        controller.attachMap(googleMap, LatLng(37.4220, -122.0841))

        val golden = goldenFile("address_confirmation_initial.png")
        googleMap.assertMatchesGoldenBlocking(golden, outputDir = golden.parentFile)
    }

    @Test
    fun updateLocation_relocatedAddressMarker_matchesGolden() {
        val googleMap = createTestMap(width = 300, height = 300)
        googleMap.enableGoldenTesting(strategy = GoldenTileStrategy.SolidColorHash())

        val controller = AddressConfirmationMapController()
        controller.attachMap(googleMap, LatLng(37.4220, -122.0841))
        controller.updateLocation(LatLng(40.0150, -105.2705))

        val golden = goldenFile("address_confirmation_updated.png")
        googleMap.assertMatchesGoldenBlocking(golden, outputDir = golden.parentFile)
    }
}
