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
    /** Attached [GoogleMap] instance, or `null` when detached. */
    var map: GoogleMap? = null
        private set

    /** Confirmation [Marker] currently placed on [map], or `null` when detached. */
    var marker: Marker? = null
        private set

    /** Most recently configured confirmation coordinates, or `null` if unset. */
    var currentCoordinates: LatLng? = null
        private set

    private var myLocationEnabled = false

    /**
     * Attaches a ready [GoogleMap], optionally applies [mapStyleOptions], centers the camera at
     * [initialCoordinates] using [DEFAULT_ZOOM], and places the confirmation marker. Tests use
     * this entry point directly; [AutocompleteAddressActivity.onMapReady] uses [bind] instead so
     * doc-tagged sample snippets remain self-contained.
     *
     * @param googleMap The initialized [GoogleMap] instance to manage.
     * @param initialCoordinates Initial lat/lng to center the camera and place the marker at.
     * @param mapStyleOptions Optional map style applied to [googleMap].
     * @return `true` if styling succeeded or no style was provided, `false` if style parsing failed.
     */
    @SuppressLint("MissingPermission")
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
        if (myLocationEnabled) {
            googleMap.isMyLocationEnabled = true
        }
        return styleApplied
    }

    /**
     * Binds an already-configured [GoogleMap] and confirmation [Marker] created outside the
     * controller (for example, inside documentation-tagged `onMapReady` sample code), applying any
     * pending My Location state.
     *
     * @param googleMap The initialized [GoogleMap] instance.
     * @param initialCoordinates Initial coordinates associated with the marker.
     * @param confirmationMarker The confirmation marker added to [googleMap], if any.
     */
    @SuppressLint("MissingPermission")
    fun bind(googleMap: GoogleMap, initialCoordinates: LatLng, confirmationMarker: Marker?) {
        map = googleMap
        currentCoordinates = initialCoordinates
        marker = confirmationMarker
        if (myLocationEnabled) {
            googleMap.isMyLocationEnabled = true
        }
    }

    /**
     * Moves the confirmation marker and camera to [coordinates].
     *
     * @param coordinates Updated confirmation marker position.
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

    /**
     * Enables or disables the My Location layer on the attached map, persisting the setting if the
     * map is not yet ready.
     *
     * @param enabled Whether the My Location layer should be enabled.
     */
    @SuppressLint("MissingPermission")
    fun setMyLocationEnabled(enabled: Boolean) {
        myLocationEnabled = enabled
        map?.isMyLocationEnabled = enabled
    }

    /** Detaches the current map and clears the tracked marker reference. */
    fun detach() {
        map = null
        marker = null
    }

    companion object {
        /** Default zoom level applied when focusing on the confirmed address. */
        const val DEFAULT_ZOOM = 15f
    }
}
