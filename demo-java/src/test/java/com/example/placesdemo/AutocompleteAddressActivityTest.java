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

import android.widget.EditText;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.AddressComponent;
import com.google.android.libraries.places.api.model.AddressComponents;
import com.google.android.libraries.places.api.model.Place;
import com.google.maps.android.robolectric.MapsRobolectricTestRunner;
import com.google.maps.android.robolectric.shadows.ShadowGoogleMap;
import com.google.maps.android.robolectric.shadows.ShadowSupportMapFragment;
import com.google.maps.android.robolectric.truth.LatLngSubject;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.annotation.Config;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.util.ReflectionHelpers;

/**
 * Robolectric integration tests for {@link AutocompleteAddressActivity} verifying address form
 * population and confirmation {@link SupportMapFragment} camera/marker state.
 */
@RunWith(MapsRobolectricTestRunner.class)
@Config(sdk = 34)
public class AutocompleteAddressActivityTest {

    @Before
    public void setUp() {
        if (!Places.isInitialized()) {
            Places.initializeWithNewPlacesApiEnabled(
                    ApplicationProvider.getApplicationContext(), "fake_api_key");
        }
    }

    @Test
    public void fillInAddress_populatesFormFieldsAndShowsConfirmationMap() {
        LatLng location = new LatLng(37.4220, -122.0841);
        AddressComponents components =
                AddressComponents.newInstance(
                        Arrays.asList(
                                AddressComponent.builder(
                                                "1600", Collections.singletonList("street_number"))
                                        .build(),
                                AddressComponent.builder(
                                                "Amphitheatre Pkwy",
                                                Collections.singletonList("route"))
                                        .setShortName("Amphitheatre Pkwy")
                                        .build(),
                                AddressComponent.builder(
                                                "Mountain View",
                                                Collections.singletonList("locality"))
                                        .build(),
                                AddressComponent.builder(
                                                "California",
                                                Collections.singletonList(
                                                        "administrative_area_level_1"))
                                        .setShortName("CA")
                                        .build(),
                                AddressComponent.builder(
                                                "94043", Collections.singletonList("postal_code"))
                                        .build(),
                                AddressComponent.builder(
                                                "1351",
                                                Collections.singletonList("postal_code_suffix"))
                                        .build(),
                                AddressComponent.builder(
                                                "United States",
                                                Collections.singletonList("country"))
                                        .build()));
        Place place =
                Place.builder().setLocation(location).setAddressComponents(components).build();

        try (ActivityScenario<AutocompleteAddressActivity> scenario =
                ActivityScenario.launch(AutocompleteAddressActivity.class)) {
            scenario.onActivity(activity -> {
                activity.fillInAddress(place);
                activity.getSupportFragmentManager().executePendingTransactions();
                ShadowLooper.idleMainLooper();

                assertThat(textOf(activity, R.id.autocomplete_address1))
                        .isEqualTo("1600 Amphitheatre Pkwy");
                assertThat(textOf(activity, R.id.autocomplete_city)).isEqualTo("Mountain View");
                assertThat(textOf(activity, R.id.autocomplete_state)).isEqualTo("CA");
                assertThat(textOf(activity, R.id.autocomplete_postal)).isEqualTo("94043-1351");
                assertThat(textOf(activity, R.id.autocomplete_country)).isEqualTo("United States");

                SupportMapFragment mapFragment =
                        (SupportMapFragment)
                                activity.getSupportFragmentManager().findFragmentByTag("MAP");
                assertThat(mapFragment).isNotNull();

                GoogleMap map = resolveAttachedGoogleMap(mapFragment);
                assertThat(map).isNotNull();
                LatLngSubject.assertThat(map.getCameraPosition().target).isWithin(5.0).of(location);
                assertThat(map.getCameraPosition().zoom)
                        .isEqualTo(AddressConfirmationMapController.DEFAULT_ZOOM);
                ShadowGoogleMap shadowMap = Shadow.extract(map);
                assertThat(shadowMap.getMarkers()).hasSize(1);
                LatLngSubject.assertThat(shadowMap.getMarkers().get(0).getPosition())
                        .isWithin(1.0)
                        .of(location);
            });
        }
    }

    private static GoogleMap resolveAttachedGoogleMap(SupportMapFragment fragment) {
        ShadowSupportMapFragment shadowFragment = Shadow.extract(fragment);
        GoogleMap internalMap = ReflectionHelpers.getField(shadowFragment, "googleMap");
        if (internalMap != null) {
            return internalMap;
        }
        AtomicReference<GoogleMap> mapRef = new AtomicReference<>();
        fragment.getMapAsync(mapRef::set);
        ShadowLooper.idleMainLooper();
        return mapRef.get();
    }

    private static String textOf(AutocompleteAddressActivity activity, int viewId) {
        return ((EditText) activity.findViewById(viewId)).getText().toString();
    }
}
