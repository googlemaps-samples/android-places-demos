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

package com.example.placesuikit3d

import com.google.android.gms.maps3d.model.Map3DMode
import com.google.android.gms.maps3d.model.latLngAltitude
import com.google.common.truth.Truth.assertThat
import com.google.maps.android.robolectric.maps3d.Maps3DRobolectricTestRunner
import com.google.maps.android.robolectric.maps3d.shadow
import com.google.maps.android.robolectric.maps3d.truth.Maps3DTruth
import com.google.maps.android.robolectric.maps3d.withTestMap3D
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * Headless JVM Robolectric tests for [Places3DMapManager] using `maps3d-robolectric-testing`.
 */
@RunWith(Maps3DRobolectricTestRunner::class)
@Config(sdk = [34])
class Places3DMapManagerTest {

    @Test
    fun attachMap_setsHybridModeAndInitialBoulderCamera() = withTestMap3D { map3D ->
        val selectedPlaces = mutableListOf<String>()
        val manager = Places3DMapManager { selectedPlaces.add(it) }

        manager.attachMap(map3D)

        assertThat(manager.isAttached()).isTrue()
        Maps3DTruth.assertThat(map3D).hasMapMode(Map3DMode.HYBRID)
        Maps3DTruth.assertThat(map3D).hasCameraCenterNear(
            Places3DMapManager.initialCamera.center.latitude,
            Places3DMapManager.initialCamera.center.longitude,
        )
    }

    @Test
    fun flyToLandmark_updatesCameraAndFlyToOptions() = withTestMap3D { map3D ->
        val manager = Places3DMapManager {}
        manager.attachMap(map3D)

        val flatirons = Landmark(
            id = "ChIJfXOTtWbsa4cRmW07qJRB6_8",
            name = "The Flatirons",
            location = latLngAltitude {
                latitude = 39.9880
                longitude = -105.2930
                altitude = 2100.0
            },
        )
        manager.flyToLandmark(flatirons)

        Maps3DTruth.assertThat(map3D).hasCameraCenterNear(39.9880, -105.2930)
        Maps3DTruth.assertThat(map3D).hasCameraAltitudeWithin(2100.0)
        assertThat(map3D.shadow.lastFlyToOptions?.durationInMillis)
            .isEqualTo(Places3DMapManager.LANDMARK_FLY_DURATION_MS)
        assertThat(map3D.shadow.lastFlyToOptions?.endCamera?.range)
            .isEqualTo(Places3DMapManager.LANDMARK_RANGE_METERS)
    }

    @Test
    fun flyToLocationAndMoveToDefault_updateCameraCenter() = withTestMap3D { map3D ->
        val manager = Places3DMapManager {}
        manager.attachMap(map3D)

        manager.flyToLocation(latitude = 40.0177, longitude = -105.2819, altitude = 1620.0)
        Maps3DTruth.assertThat(map3D).hasCameraCenterNear(40.0177, -105.2819)
        assertThat(map3D.shadow.lastFlyToOptions?.endCamera?.range)
            .isEqualTo(Places3DMapManager.USER_LOCATION_RANGE_METERS)

        manager.moveToDefaultLocation()
        Maps3DTruth.assertThat(map3D).hasCameraCenterNear(
            Places3DMapManager.initialCamera.center.latitude,
            Places3DMapManager.initialCamera.center.longitude,
        )
    }

    @Test
    fun simulateMapClick_withPlaceIdNotifiesCallbackAndConsumesEvent() = withTestMap3D { map3D ->
        val selectedPlaces = mutableListOf<String>()
        val manager = Places3DMapManager { selectedPlaces.add(it) }
        manager.attachMap(map3D)

        val clickPoint = latLngAltitude {
            latitude = 40.0177
            longitude = -105.2819
            altitude = 1620.0
        }

        val consumedWithPlace = map3D.shadow.simulateMapClick(clickPoint, "ChIJiTEGLibsa4cRepH7ZMFEcJ8")
        assertThat(consumedWithPlace).isTrue()
        assertThat(selectedPlaces).containsExactly("ChIJiTEGLibsa4cRepH7ZMFEcJ8")

        val consumedWithoutPlace = map3D.shadow.simulateMapClick(clickPoint)
        assertThat(consumedWithoutPlace).isFalse()
        assertThat(selectedPlaces).hasSize(1)

        manager.detach()
        assertThat(manager.isAttached()).isFalse()
        val consumedAfterDetach = map3D.shadow.simulateMapClick(clickPoint, "place_after_detach")
        assertThat(consumedAfterDetach).isFalse()
    }
}
