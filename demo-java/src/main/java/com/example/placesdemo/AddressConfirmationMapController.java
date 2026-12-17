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

    /**
     * Attaches a ready {@link GoogleMap}, optionally applies {@code mapStyleOptions}, centers the
     * camera at {@code initialCoordinates} using {@link #DEFAULT_ZOOM}, and places the marker.
     *
     * @return {@code true} if styling succeeded or no style was provided, {@code false} if parsing
     *     failed.
     */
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
        return styleApplied;
    }

    /** Moves the confirmation marker and camera to {@code coordinates}. */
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

    @SuppressLint("MissingPermission")
    public void setMyLocationEnabled(boolean enabled) {
        if (map != null) {
            map.setMyLocationEnabled(enabled);
        }
    }

    public void detach() {
        map = null;
        marker = null;
    }

    @Nullable
    public GoogleMap getMap() {
        return map;
    }

    @Nullable
    public Marker getMarker() {
        return marker;
    }

    @Nullable
    public LatLng getCurrentCoordinates() {
        return currentCoordinates;
    }
}
