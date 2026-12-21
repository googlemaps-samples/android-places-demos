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

package com.example.placesdemo;

import android.annotation.SuppressLint;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

/**
 * Encapsulates {@link GoogleMap} styling, camera positioning, and confirmation marker updates for
 * {@link AutocompleteAddressActivity} so address confirmation map logic can be tested on the JVM.
 */
public class AddressConfirmationMapController {
    public static final float DEFAULT_ZOOM = 15f;

    @Nullable private GoogleMap map;
    @Nullable private Marker marker;
    @Nullable private LatLng currentCoordinates;
    private boolean myLocationEnabled = false;

    /**
     * Attaches a ready {@link GoogleMap}, optionally applies {@code mapStyleOptions}, centers the
     * camera at {@code initialCoordinates} using {@link #DEFAULT_ZOOM}, and places the marker.
     * Tests use this entry point directly; {@link AutocompleteAddressActivity#onMapReady} uses
     * {@link #bind} instead so doc-tagged sample snippets remain self-contained.
     *
     * @param googleMap The initialized {@link GoogleMap} instance to manage.
     * @param initialCoordinates Initial lat/lng to center the camera and place the marker at.
     * @param mapStyleOptions Optional map style applied to {@code googleMap}.
     * @return {@code true} if styling succeeded or no style was provided, {@code false} if parsing
     *     failed.
     */
    @SuppressLint("MissingPermission")
    public boolean attachMap(
            @NonNull GoogleMap googleMap,
            @NonNull LatLng initialCoordinates,
            @Nullable MapStyleOptions mapStyleOptions) {
        this.map = googleMap;
        this.currentCoordinates = initialCoordinates;
        boolean styleApplied = true;
        if (mapStyleOptions != null) {
            styleApplied = googleMap.setMapStyle(mapStyleOptions);
        }
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(initialCoordinates, DEFAULT_ZOOM));
        if (marker != null) {
            marker.remove();
        }
        marker = googleMap.addMarker(new MarkerOptions().position(initialCoordinates));
        if (myLocationEnabled) {
            googleMap.setMyLocationEnabled(true);
        }
        return styleApplied;
    }

    /**
     * Binds an already-configured {@link GoogleMap} and confirmation {@link Marker} created outside
     * the controller (for example, inside documentation-tagged {@code onMapReady} sample code),
     * applying any pending My Location state.
     *
     * @param googleMap The initialized {@link GoogleMap} instance.
     * @param initialCoordinates Initial coordinates associated with the marker.
     * @param confirmationMarker The confirmation marker added to {@code googleMap}, if any.
     */
    @SuppressLint("MissingPermission")
    public void bind(
            @NonNull GoogleMap googleMap,
            @NonNull LatLng initialCoordinates,
            @Nullable Marker confirmationMarker) {
        this.map = googleMap;
        this.currentCoordinates = initialCoordinates;
        this.marker = confirmationMarker;
        if (myLocationEnabled) {
            googleMap.setMyLocationEnabled(true);
        }
    }

    /**
     * Moves the confirmation marker and camera to {@code coordinates}.
     *
     * @param coordinates Updated confirmation marker position.
     */
    public void updateLocation(@NonNull LatLng coordinates) {
        this.currentCoordinates = coordinates;
        if (map == null) {
            return;
        }
        if (marker != null) {
            marker.setPosition(coordinates);
        } else {
            marker = map.addMarker(new MarkerOptions().position(coordinates));
        }
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(coordinates, DEFAULT_ZOOM));
    }

    /**
     * Enables or disables the My Location layer on the attached map, persisting the setting if the
     * map is not yet ready.
     *
     * @param enabled Whether the My Location layer should be enabled.
     */
    @SuppressLint("MissingPermission")
    public void setMyLocationEnabled(boolean enabled) {
        this.myLocationEnabled = enabled;
        if (map != null) {
            map.setMyLocationEnabled(enabled);
        }
    }

    /** Detaches the current map and clears the tracked marker reference. */
    public void detach() {
        map = null;
        marker = null;
    }

    /** Returns the attached {@link GoogleMap}, or {@code null} if detached. */
    @Nullable
    public GoogleMap getMap() {
        return map;
    }

    /** Returns the active confirmation {@link Marker}, or {@code null} if detached. */
    @Nullable
    public Marker getMarker() {
        return marker;
    }

    /** Returns the most recently configured confirmation coordinates, or {@code null} if unset. */
    @Nullable
    public LatLng getCurrentCoordinates() {
        return currentCoordinates;
    }
}
