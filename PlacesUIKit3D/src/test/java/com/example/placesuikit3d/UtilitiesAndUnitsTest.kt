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

package com.example.placesuikit3d

import com.example.placesuikit3d.utils.DEFAULT_HEADING
import com.example.placesuikit3d.utils.DEFAULT_RANGE
import com.example.placesuikit3d.utils.DEFAULT_ROLL
import com.example.placesuikit3d.utils.DEFAULT_TILT
import com.example.placesuikit3d.utils.ImperialUnitsConverter
import com.example.placesuikit3d.utils.MetricUnitsConverter
import com.example.placesuikit3d.utils.feet
import com.example.placesuikit3d.utils.getUnitsConverter
import com.example.placesuikit3d.utils.km
import com.example.placesuikit3d.utils.meters
import com.example.placesuikit3d.utils.miles
import com.example.placesuikit3d.utils.toCameraString
import com.example.placesuikit3d.utils.toCompassDirection
import com.example.placesuikit3d.utils.toFeet
import com.example.placesuikit3d.utils.toHeading
import com.example.placesuikit3d.utils.toKilometers
import com.example.placesuikit3d.utils.toMiles
import com.example.placesuikit3d.utils.toRange
import com.example.placesuikit3d.utils.toRoll
import com.example.placesuikit3d.utils.toTilt
import com.example.placesuikit3d.utils.toValidCamera
import com.example.placesuikit3d.utils.toValidLocation
import com.example.placesuikit3d.utils.wrapIn
import com.google.android.gms.maps3d.model.Camera
import com.google.android.gms.maps3d.model.LatLngAltitude
import com.google.android.gms.maps3d.model.camera
import com.google.android.gms.maps3d.model.latLngAltitude
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * Pure-JVM unit tests for [com.example.placesuikit3d.utils] camera validation, compass
 * formatting, and distance unit conversions.
 */
class UtilitiesAndUnitsTest {

    @Test
    fun cameraValidation_clampsAndWrapsOutOfRangeValues() {
        val nullCamera: Camera? = null
        assertThat(nullCamera.toValidCamera()).isEqualTo(Camera.DEFAULT_CAMERA)

        val invalidLocation = latLngAltitude {
            latitude = 120.0
            longitude = -210.0
            altitude = -50.0
        }
        val validLocation = invalidLocation.toValidLocation()
        assertThat(validLocation.latitude).isEqualTo(90.0)
        assertThat(validLocation.longitude).isEqualTo(-180.0)
        assertThat(validLocation.altitude).isEqualTo(0.0)

        val overMaxAltitude = latLngAltitude {
            latitude = 40.0
            longitude = -105.0
            altitude = LatLngAltitude.MAX_ALTITUDE_METERS + 5_000.0
        }.toValidLocation()
        assertThat(overMaxAltitude.altitude).isEqualTo(LatLngAltitude.MAX_ALTITUDE_METERS)

        assertThat((null as Number?).toHeading()).isEqualTo(DEFAULT_HEADING)
        assertThat((null as Number?).toTilt()).isEqualTo(DEFAULT_TILT)
        assertThat((null as Number?).toRoll()).isEqualTo(DEFAULT_ROLL)
        assertThat((null as Number?).toRange()).isEqualTo(DEFAULT_RANGE)

        assertThat((-10.0).toHeading()).isEqualTo(350.0)
        assertThat(370.0.toHeading()).isEqualTo(10.0)
        assertThat(110.0.toTilt()).isEqualTo(90.0)
        assertThat((-5.0).toTilt()).isEqualTo(0.0)
        assertThat((-10.0).toRange()).isEqualTo(0.0)
        assertThat(10.0.wrapIn(0.0, 360.0)).isEqualTo(10.0)
    }

    @Test
    fun toCompassDirection_mapsCardinalAndIntercardinalHeadings() {
        assertThat(0.toCompassDirection()).isEqualTo("N")
        assertThat(45.toCompassDirection()).isEqualTo("NE")
        assertThat(90.toCompassDirection()).isEqualTo("E")
        assertThat(180.toCompassDirection()).isEqualTo("S")
        assertThat(270.toCompassDirection()).isEqualTo("W")
        assertThat((-90).toCompassDirection()).isEqualTo("W")
        assertThat(405.toCompassDirection()).isEqualTo("NE")
    }

    @Test
    fun toCameraString_formatsValidCameraProperties() {
        val sampleCamera = camera {
            center = latLngAltitude {
                latitude = 39.9880
                longitude = -105.2930
                altitude = 2100.0
            }
            heading = 26.0
            tilt = 67.0
            range = 4000.0
        }
        val formatted = sampleCamera.toCameraString()
        assertThat(formatted).contains("latitude = 39.988000")
        assertThat(formatted).contains("longitude = -105.293000")
        assertThat(formatted).contains("altitude = 2100.0")
        assertThat(formatted).contains("heading = 26.0")
        assertThat(formatted).contains("tilt = 67.0")
        assertThat(formatted).contains("range = 4000.0")
    }

    @Test
    fun unitsConversion_convertsBetweenMetricAndImperial() {
        assertThat(1.km.value).isEqualTo(1000.0)
        assertThat(1000.meters.toKilometers).isWithin(0.001).of(1.0)
        assertThat(100.feet.toFeet).isWithin(0.01).of(100.0)
        assertThat(1.miles.toMiles).isWithin(0.001).of(1.0)
        assertThat((500.meters - 100.meters).value).isEqualTo(400.0)

        assertThat(getUnitsConverter("US")).isSameInstanceAs(ImperialUnitsConverter)
        assertThat(getUnitsConverter("AU")).isSameInstanceAs(MetricUnitsConverter)
        assertThat(getUnitsConverter(null)).isSameInstanceAs(MetricUnitsConverter)

        assertThat(MetricUnitsConverter.toDistanceUnits(500.meters).unitsTemplate)
            .isEqualTo(R.string.in_meters)
        assertThat(MetricUnitsConverter.toDistanceUnits(1500.meters).unitsTemplate)
            .isEqualTo(R.string.in_kilometers)
        assertThat(ImperialUnitsConverter.toDistanceUnits(200.feet).unitsTemplate)
            .isEqualTo(R.string.in_feet)
        assertThat(ImperialUnitsConverter.toDistanceUnits(1.miles).unitsTemplate)
            .isEqualTo(R.string.in_miles)
    }
}
