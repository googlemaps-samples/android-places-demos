/*
 * Copyright 2018 Google LLC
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

import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.TextUtils;
import android.text.style.StyleSpan;
import android.widget.TextView;
import androidx.annotation.Nullable;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.libraries.places.api.model.AutocompletePrediction;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.model.RoutingSummary;
import com.google.android.libraries.places.api.net.FetchPlaceResponse;
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsResponse;
import com.google.android.libraries.places.api.net.SearchByTextResponse;
import com.google.android.libraries.places.api.net.SearchNearbyResponse;
import java.util.Arrays;
import java.util.List;

/** Utility class for converting objects to viewable strings and back. */
public final class StringUtil {

    private static final String FIELD_SEPARATOR = "\n\t";
    private static final String RESULT_SEPARATOR = "\n---\n\t";

    static void prepend(TextView textView, String prefix) {
        textView.setText(prefix + "\n\n" + textView.getText());
    }

    @Nullable
    static LatLngBounds convertToLatLngBounds(
            @Nullable String southWest, @Nullable String northEast) {
        LatLng southWestLatLng = convertToLatLng(southWest);
        LatLng northEastLatLng = convertToLatLng(northEast);
        if (southWestLatLng == null || northEastLatLng == null) {
            return null;
        }

        return new LatLngBounds(southWestLatLng, northEastLatLng);
    }

    @Nullable
    static LatLng convertToLatLng(@Nullable String value) {
        if (TextUtils.isEmpty(value)) {
            return null;
        }

        String[] split = value.split(",", -1);
        if (split.length != 2) {
            return null;
        }

        try {
            return new LatLng(Double.parseDouble(split[0]), Double.parseDouble(split[1]));
        } catch (NullPointerException | NumberFormatException e) {
            return null;
        }
    }

    static List<String> countriesStringToArrayList(String countriesString) {

        // Allow these delimiters: , ; | / \
        return Arrays.asList(countriesString.replaceAll("\\s", "|").split("[,;|/\\\\]", -1));
    }

    static String stringify(FindAutocompletePredictionsResponse response, boolean raw) {
        StringBuilder builder = new StringBuilder();

        builder.append(response.getAutocompletePredictions().size())
                .append(" Autocomplete Predictions Results:");

        if (raw) {
            builder.append(RESULT_SEPARATOR);
            appendListToStringBuilder(builder, response.getAutocompletePredictions());
        } else {
            for (AutocompletePrediction autocompletePrediction :
                    response.getAutocompletePredictions()) {
                builder.append(RESULT_SEPARATOR)
                        .append(autocompletePrediction.getFullText(/* matchStyle */ null));
            }
        }

        return builder.toString();
    }

    static String stringify(FetchPlaceResponse response, boolean raw) {
        StringBuilder builder = new StringBuilder();

        builder.append("Fetch Place Result:").append(RESULT_SEPARATOR);
        if (raw) {
            builder.append(response.getPlace());
        } else {
            builder.append(stringify(response.getPlace()));
        }

        return builder.toString();
    }

    /**
     * Formats a {@link SearchByTextResponse} into a human-readable or raw diagnostic string.
     *
     * <p>In formatted mode, each returned {@link Place} is summarized with its display name, ID,
     * formatted address, and rating. If routing summaries were requested and returned alongside the
     * places, they are appended at the end.
     */
    static String stringify(SearchByTextResponse response, boolean raw) {
        return stringifyPlacesSearchResult(
                "Text Search Results:", response.getPlaces(), response.getRoutingSummaries(), raw);
    }

    /** Formats a {@link SearchNearbyResponse} into a human-readable or raw diagnostic string. */
    static String stringify(SearchNearbyResponse response, boolean raw) {
        return stringifyPlacesSearchResult(
                "Nearby Search Results:",
                response.getPlaces(),
                response.getRoutingSummaries(),
                raw);
    }

    private static String stringifyPlacesSearchResult(
            String headerLabel,
            List<Place> places,
            @Nullable List<RoutingSummary> routingSummaries,
            boolean raw) {
        StringBuilder builder = new StringBuilder();
        builder.append(places.size()).append(" ").append(headerLabel);

        if (raw) {
            builder.append(RESULT_SEPARATOR);
            appendListToStringBuilder(builder, places);
        } else {
            for (Place place : places) {
                builder.append(RESULT_SEPARATOR)
                        .append(
                                place.getDisplayName() != null
                                        ? place.getDisplayName()
                                        : "Unnamed Place")
                        .append(" [")
                        .append(place.getId() != null ? place.getId() : "no_id")
                        .append("]");
                if (place.getFormattedAddress() != null) {
                    builder.append(FIELD_SEPARATOR)
                            .append("Address: ")
                            .append(place.getFormattedAddress());
                }
                if (place.getRating() != null) {
                    builder.append(FIELD_SEPARATOR).append("Rating: ").append(place.getRating());
                }
            }
        }

        if (routingSummaries != null && !routingSummaries.isEmpty()) {
            builder.append(RESULT_SEPARATOR)
                    .append(routingSummaries.size())
                    .append(" Routing Summaries:");
            if (raw) {
                builder.append(RESULT_SEPARATOR);
                appendListToStringBuilder(builder, routingSummaries);
            } else {
                for (RoutingSummary summary : routingSummaries) {
                    builder.append(RESULT_SEPARATOR).append(summary);
                }
            }
        }

        return builder.toString();
    }

    static String stringify(Place place) {
        return place.getDisplayName() + " (" + place.getFormattedAddress() + ")";
    }

    static String stringify(@Nullable AutocompletePrediction prediction) {
        if (prediction == null) {
            return "";
        }
        String primary = prediction.getPrimaryText(new StyleSpan(Typeface.BOLD)).toString();
        String secondary = prediction.getSecondaryText(new StyleSpan(Typeface.NORMAL)).toString();
        return primary + " (" + secondary + ")";
    }

    static String stringify(Uri uri) {
        return uri.toString();
    }

    static String stringify(Bitmap bitmap) {
        StringBuilder builder = new StringBuilder();

        builder.append("Photo size (width x height)")
                .append(RESULT_SEPARATOR)
                .append(bitmap.getWidth())
                .append(", ")
                .append(bitmap.getHeight());

        return builder.toString();
    }

    public static String stringifyAutocompleteWidget(Place place, boolean raw) {
        StringBuilder builder = new StringBuilder();

        builder.append("Autocomplete Widget Result:").append(RESULT_SEPARATOR);

        if (raw) {
            builder.append(place);
        } else {
            builder.append(stringify(place));
        }

        return builder.toString();
    }

    public static String stringifyAutocompletePrediction(
            @Nullable AutocompletePrediction prediction, boolean raw) {
        StringBuilder builder = new StringBuilder();

        builder.append("Autocomplete Prediction Result:").append(RESULT_SEPARATOR);

        if (raw) {
            builder.append(prediction);
        } else {
            builder.append(stringify(prediction));
        }

        return builder.toString();
    }

    private static <T> void appendListToStringBuilder(StringBuilder builder, List<T> items) {
        if (items.isEmpty()) {
            return;
        }

        builder.append(items.get(0));
        for (int i = 1; i < items.size(); i++) {
            builder.append(RESULT_SEPARATOR);
            builder.append(items.get(i));
        }
    }
}
