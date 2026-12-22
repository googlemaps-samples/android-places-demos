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

import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PointOfInterest

/**
 * Encapsulates [GoogleMap] interactions for Place Details UI Kit activities so map camera
 * positioning and POI click routing can be unit-tested on the host JVM without an Activity.
 */
class PlaceDetailsMapController(private val onPoiSelected: (PointOfInterest) -> Unit) {
    private var googleMap: GoogleMap? = null

    /**
     * Attaches a ready [GoogleMap] instance and wires POI click callbacks.
     */
    fun attachMap(map: GoogleMap) {
        detach()
        googleMap = map
        map.setOnPoiClickListener { poi ->
            onPoiSelected(poi)
        }
    }

    /**
     * Moves the camera to the specified geographic coordinates at [zoom].
     */
    fun moveToLocation(latitude: Double, longitude: Double, zoom: Float = DEFAULT_USER_ZOOM) {
        moveToLatLng(LatLng(latitude, longitude), zoom)
    }

    /**
     * Moves the camera to [target] at [zoom].
     */
    fun moveToLatLng(target: LatLng, zoom: Float = DEFAULT_USER_ZOOM) {
        googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(target, zoom))
    }

    /** Centers the map on the fallback location (Sydney) when device location is unavailable. */
    fun moveToSydney() {
        moveToLatLng(SYDNEY_LAT_LNG, DEFAULT_FALLBACK_ZOOM)
    }

    /** Releases the attached [GoogleMap] reference to avoid Activity memory leaks. */
    fun detach() {
        googleMap?.setOnPoiClickListener(null)
        googleMap = null
    }

    /** Returns `true` when a [GoogleMap] is currently attached to this controller. */
    fun isAttached(): Boolean = googleMap != null

    companion object {
        /** Fallback map center in Sydney used when device location is unavailable. */
        val SYDNEY_LAT_LNG: LatLng = LatLng(-33.8688, 151.2093)

        /** Default zoom level applied when centering on the Sydney fallback location. */
        const val DEFAULT_FALLBACK_ZOOM: Float = 13f

        /** Default zoom level applied when centering on the user's location or a POI. */
        const val DEFAULT_USER_ZOOM: Float = 15f
    }
}
