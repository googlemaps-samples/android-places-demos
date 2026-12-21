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

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.model.LatLng;
import com.google.maps.android.robolectric.MapsRobolectricTestRunner;
import com.google.maps.android.testing.golden.GoldenTileStrategy;
import com.google.maps.android.testing.golden.GoogleMapExtensionsKt;
import java.io.File;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

/**
 * Deterministic offline golden screenshot tests for {@link AddressConfirmationMapController}.
 *
 * <p>Record baselines with {@code ./gradlew :demo-java:testDebugUnitTest
 * -Dmaps.golden.record=true}.
 */
@RunWith(MapsRobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34)
public class AddressConfirmationGoldenTest {

    private GoogleMap googleMap;

    @Before
    public void setUp() {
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
    }

    private File goldenFile(String fileName) {
        File moduleRelative = new File("src/test/resources/goldens/" + fileName);
        File rootRelative = new File("demo-java/src/test/resources/goldens/" + fileName);
        return new File("demo-java").isDirectory() ? rootRelative : moduleRelative;
    }

    @Test
    public void attachMap_initialAddressMarker_matchesGolden() {
        GoogleMapExtensionsKt.enableGoldenTesting(
                googleMap, new GoldenTileStrategy.CoordinateGrid(), 256, false, -1000f);

        AddressConfirmationMapController controller = new AddressConfirmationMapController();
        controller.attachMap(googleMap, new LatLng(37.4220, -122.0841), null);

        File golden = goldenFile("address_confirmation_java_initial.png");
        GoogleMapExtensionsKt.assertMatchesGoldenBlocking(
                googleMap,
                golden,
                0.001,
                0,
                null,
                golden.getParentFile(),
                Boolean.getBoolean("maps.golden.record"));
    }

    @Test
    public void updateLocation_relocatedAddressMarker_matchesGolden() {
        GoogleMapExtensionsKt.enableGoldenTesting(
                googleMap, new GoldenTileStrategy.SolidColorHash(), 256, false, -1000f);

        AddressConfirmationMapController controller = new AddressConfirmationMapController();
        controller.attachMap(googleMap, new LatLng(37.4220, -122.0841), null);
        controller.updateLocation(new LatLng(40.0150, -105.2705));

        File golden = goldenFile("address_confirmation_java_updated.png");
        GoogleMapExtensionsKt.assertMatchesGoldenBlocking(
                googleMap,
                golden,
                0.001,
                0,
                null,
                golden.getParentFile(),
                Boolean.getBoolean("maps.golden.record"));
    }
}
