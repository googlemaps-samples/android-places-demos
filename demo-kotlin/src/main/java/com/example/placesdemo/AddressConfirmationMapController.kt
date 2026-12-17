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

import android.annotation.SuppressLint
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

/**
 * Encapsulates [GoogleMap] styling, camera positioning, and confirmation marker updates for
 * [AutocompleteAddressActivity] so address confirmation map logic can be tested on the host JVM.
 */
class AddressConfirmationMapController {
    var map: GoogleMap? = null
        private set

    var marker: Marker? = null
        private set

    var currentCoordinates: LatLng? = null
        private set

    /**
     * Attaches a ready [GoogleMap], optionally applies [mapStyleOptions], centers the camera at
     * [initialCoordinates] using [DEFAULT_ZOOM], and places the confirmation marker.
     *
     * @return `true` if styling succeeded or no style was provided, `false` if style parsing failed.
     */
    fun attachMap(
        googleMap: GoogleMap,
        initialCoordinates: LatLng,
        mapStyleOptions: MapStyleOptions? = null,
    ): Boolean {
        map = googleMap
        currentCoordinates = initialCoordinates
        val styleApplied = if (mapStyleOptions != null) {
            googleMap.setMapStyle(mapStyleOptions)
        } else {
            true
        }
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(initialCoordinates, DEFAULT_ZOOM))
        marker?.remove()
        marker = googleMap.addMarker(MarkerOptions().position(initialCoordinates))
        return styleApplied
    }

    /**
     * Moves the confirmation marker and camera to [coordinates].
     */
    fun updateLocation(coordinates: LatLng) {
        currentCoordinates = coordinates
        val attachedMap = map ?: return
        val existingMarker = marker
        if (existingMarker != null) {
            existingMarker.position = coordinates
        } else {
            marker = attachedMap.addMarker(MarkerOptions().position(coordinates))
        }
        attachedMap.moveCamera(CameraUpdateFactory.newLatLngZoom(coordinates, DEFAULT_ZOOM))
    }

    @SuppressLint("MissingPermission")
    fun setMyLocationEnabled(enabled: Boolean) {
        map?.isMyLocationEnabled = enabled
    }

    fun detach() {
        map = null
        marker = null
    }

    companion object {
        const val DEFAULT_ZOOM = 15f
    }
}
