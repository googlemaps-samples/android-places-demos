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

import android.net.Uri;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.net.FetchPlaceResponse;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.annotation.Config;

/**
 * Unit tests for {@link StringUtil} coordinate parsing, country list splitting, and Place
 * formatting.
 */
@RunWith(AndroidJUnit4.class)
@Config(sdk = 34)
public class AddressAndStringUtilTest {

    @Test
    public void convertToLatLng_parsesValidAndRejectsInvalidInputs() {
        assertThat(StringUtil.convertToLatLng("37.4220,-122.0841"))
                .isEqualTo(new LatLng(37.4220, -122.0841));
        assertThat(StringUtil.convertToLatLng(null)).isNull();
        assertThat(StringUtil.convertToLatLng("")).isNull();
        assertThat(StringUtil.convertToLatLng("invalid")).isNull();
        assertThat(StringUtil.convertToLatLng("37.4220,not_a_number")).isNull();
    }

    @Test
    public void convertToLatLngBounds_createsBoundsWhenBothCornersValid() {
        LatLngBounds bounds = StringUtil.convertToLatLngBounds("-33.9,151.1", "-33.8,151.3");
        assertThat(bounds).isNotNull();
        assertThat(bounds.southwest).isEqualTo(new LatLng(-33.9, 151.1));
        assertThat(bounds.northeast).isEqualTo(new LatLng(-33.8, 151.3));

        assertThat(StringUtil.convertToLatLngBounds(null, "-33.8,151.3")).isNull();
        assertThat(StringUtil.convertToLatLngBounds("-33.9,151.1", "bad")).isNull();
    }

    @Test
    public void countriesStringToArrayList_splitsAllSupportedDelimiters() {
        assertThat(StringUtil.countriesStringToArrayList("US,AU;GB|CA/NZ\\JP"))
                .containsExactly("US", "AU", "GB", "CA", "NZ", "JP")
                .inOrder();
    }

    @Test
    public void stringify_formatsPlaceAndFetchPlaceResponse() {
        Place place =
                Place.builder()
                        .setDisplayName("Googleplex")
                        .setFormattedAddress("1600 Amphitheatre Pkwy")
                        .build();

        assertThat(StringUtil.stringify(place)).isEqualTo("Googleplex (1600 Amphitheatre Pkwy)");
        assertThat(StringUtil.stringify(FetchPlaceResponse.newInstance(place), false))
                .contains("Googleplex (1600 Amphitheatre Pkwy)");
        assertThat(StringUtil.stringify(Uri.parse("https://maps.google.com")))
                .isEqualTo("https://maps.google.com");
    }
}
