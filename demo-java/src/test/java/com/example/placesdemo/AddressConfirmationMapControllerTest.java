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

import static com.google.common.truth.Truth.assertThat;

import android.Manifest;
import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.View;
import androidx.test.core.app.ApplicationProvider;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.maps.android.robolectric.MapsRobolectricTestRunner;
import com.google.maps.android.robolectric.shadows.ShadowGoogleMap;
import com.google.maps.android.robolectric.truth.LatLngSubject;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowLooper;

/** Headless JVM Robolectric tests for {@link AddressConfirmationMapController}. */
@RunWith(MapsRobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34)
public class AddressConfirmationMapControllerTest {

    private GoogleMap googleMap;
    private ShadowGoogleMap shadowMap;
    private AddressConfirmationMapController controller;

    @Before
    public void setUp() {
        Application app = ApplicationProvider.getApplicationContext();
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION);

        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        MapView mapView = new MapView(activity);
        mapView.measure(
                View.MeasureSpec.makeMeasureSpec(300, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(300, View.MeasureSpec.EXACTLY));
        mapView.layout(0, 0, 300, 300);
        mapView.onCreate(new Bundle());

        AtomicReference<GoogleMap> mapRef = new AtomicReference<>();
        mapView.getMapAsync(mapRef::set);
        ShadowLooper.idleMainLooper();

        googleMap = mapRef.get();
        assertThat(googleMap).isNotNull();
        shadowMap = Shadow.extract(googleMap);
        controller = new AddressConfirmationMapController();
    }

    @Test
    public void attachMap_appliesStyleCentersCameraAndAddsSingleMarker() {
        LatLng mountainView = new LatLng(37.4220, -122.0841);
        MapStyleOptions style =
                new MapStyleOptions(
                        "[{\"featureType\":\"poi\",\"stylers\":[{\"visibility\":\"off\"}]}]");

        boolean styled = controller.attachMap(googleMap, mountainView, style);

        assertThat(styled).isTrue();
        assertThat(controller.getCurrentCoordinates()).isEqualTo(mountainView);
        LatLngSubject.assertThat(googleMap.getCameraPosition().target)
                .isWithin(5.0)
                .of(mountainView);
        assertThat(googleMap.getCameraPosition().zoom)
                .isEqualTo(AddressConfirmationMapController.DEFAULT_ZOOM);
        assertThat(shadowMap.getMarkers()).hasSize(1);
        LatLngSubject.assertThat(shadowMap.getMarkers().get(0).getPosition())
                .isWithin(1.0)
                .of(mountainView);
        assertThat(shadowMap.getMapStyle()).isEqualTo(style);
    }

    @Test
    public void updateLocation_movesExistingMarkerWithoutDuplicating() {
        LatLng start = new LatLng(37.4220, -122.0841);
        LatLng updated = new LatLng(40.0150, -105.2705);
        controller.attachMap(googleMap, start, null);

        controller.updateLocation(updated);

        LatLngSubject.assertThat(googleMap.getCameraPosition().target).isWithin(5.0).of(updated);
        assertThat(shadowMap.getMarkers()).hasSize(1);
        LatLngSubject.assertThat(shadowMap.getMarkers().get(0).getPosition())
                .isWithin(1.0)
                .of(updated);
    }

    @Test
    public void setMyLocationEnabledAndDetach_appliesPendingStateAndClearsRefs() {
        // Verify setting My Location before map attachment is applied once attachMap runs.
        controller.setMyLocationEnabled(true);
        controller.attachMap(googleMap, new LatLng(-33.8688, 151.2093), null);
        assertThat(googleMap.isMyLocationEnabled()).isTrue();

        controller.setMyLocationEnabled(false);
        assertThat(googleMap.isMyLocationEnabled()).isFalse();

        controller.detach();
        assertThat(controller.getMap()).isNull();
        assertThat(controller.getMarker()).isNull();
    }
}
