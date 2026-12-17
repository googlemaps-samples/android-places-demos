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

import com.example.placesuikit3d.utils.feet
import com.example.placesuikit3d.utils.toValidCamera
import com.google.android.gms.maps3d.GoogleMap3D
import com.google.android.gms.maps3d.model.Camera
import com.google.android.gms.maps3d.model.Map3DMode
import com.google.android.gms.maps3d.model.camera
import com.google.android.gms.maps3d.model.flyToOptions
import com.google.android.gms.maps3d.model.latLngAltitude

/**
 * Encapsulates [GoogleMap3D] configuration, camera fly-to animations, and 3D POI click handling
 * so map interactions can be unit-tested on the host JVM via `maps3d-robolectric-testing`.
 */
class Places3DMapManager(private val onPlaceSelected: (String) -> Unit) {
    private var googleMap3D: GoogleMap3D? = null

    /**
     * Configures the [GoogleMap3D] instance with hybrid imagery, the initial Boulder camera,
     * and a click listener that forwards non-empty Place IDs to [onPlaceSelected].
     */
    fun attachMap(map3D: GoogleMap3D) {
        detach()
        googleMap3D = map3D
        map3D.setMapMode(Map3DMode.HYBRID)
        map3D.setCamera(initialCamera)
        map3D.setMap3DClickListener { event ->
            val placeId = event.placeId
            if (!placeId.isNullOrEmpty()) {
                onPlaceSelected(placeId)
                true
            } else {
                false
            }
        }
    }

    /**
     * Flies the 3D camera to the given [landmark] at a close viewing range.
     */
    fun flyToLandmark(landmark: Landmark) {
        googleMap3D?.flyCameraTo(
            flyToOptions {
                endCamera = camera {
                    center = landmark.location
                    range = LANDMARK_RANGE_METERS
                    tilt = LANDMARK_TILT_DEGREES
                }.toValidCamera()
                durationInMillis = LANDMARK_FLY_DURATION_MS
            },
        )
    }

    /**
     * Flies the 3D camera to a geographic coordinate (e.g., the user's last known location).
     */
    fun flyToLocation(latitude: Double, longitude: Double, altitude: Double) {
        val target = latLngAltitude {
            this.latitude = latitude
            this.longitude = longitude
            this.altitude = altitude
        }
        googleMap3D?.flyCameraTo(
            flyToOptions {
                endCamera = camera {
                    center = target
                    range = USER_LOCATION_RANGE_METERS
                    tilt = USER_LOCATION_TILT_DEGREES
                }.toValidCamera()
                durationInMillis = DEFAULT_FLY_DURATION_MS
            },
        )
    }

    /**
     * Flies the 3D camera back to [initialCamera].
     */
    fun moveToDefaultLocation() {
        googleMap3D?.flyCameraTo(
            flyToOptions {
                endCamera = initialCamera
                durationInMillis = DEFAULT_FLY_DURATION_MS
            },
        )
    }

    /**
     * Releases the attached [GoogleMap3D] reference.
     */
    fun detach() {
        googleMap3D?.setMap3DClickListener(null)
        googleMap3D = null
    }

    /** Returns `true` when a [GoogleMap3D] is currently attached to this manager. */
    fun isAttached(): Boolean = googleMap3D != null

    companion object {
        /** Camera range in meters used when flying to a selected landmark. */
        const val LANDMARK_RANGE_METERS = 1000.0

        /** Camera tilt in degrees used when flying to a selected landmark. */
        const val LANDMARK_TILT_DEGREES = 45.0

        /** Fly-to animation duration in milliseconds for landmark selection. */
        const val LANDMARK_FLY_DURATION_MS = 2000L

        /** Camera range in meters used when flying to the user's location. */
        const val USER_LOCATION_RANGE_METERS = 5000.0

        /** Camera tilt in degrees used when flying to the user's location. */
        const val USER_LOCATION_TILT_DEGREES = 60.0

        /** Default fly-to animation duration in milliseconds for location/reset transitions. */
        const val DEFAULT_FLY_DURATION_MS = 3000L

        /** Initial Boulder 3D camera state configured upon map attachment. */
        val initialCamera: Camera = camera {
            center = latLngAltitude {
                latitude = 39.982129291022446
                longitude = -105.30156359691158
                altitude = 8148.feet.value
            }
            heading = 26.0
            tilt = 67.0
            range = 4000.0
        }.toValidCamera()
    }
}
