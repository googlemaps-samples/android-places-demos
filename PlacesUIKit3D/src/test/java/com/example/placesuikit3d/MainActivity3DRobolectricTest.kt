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

import android.Manifest
import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.google.android.gms.maps3d.model.Map3DMode
import com.google.common.truth.Truth.assertThat
import com.google.maps.android.robolectric.maps3d.Maps3DRobolectricTestRunner
import com.google.maps.android.robolectric.maps3d.getMap3DBlocking
import com.google.maps.android.robolectric.maps3d.requireMap3DView
import com.google.maps.android.robolectric.maps3d.truth.Maps3DTruth
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * Robolectric UI integration tests for [MainActivity] verifying the hosted `Map3DView` in the
 * Compose hierarchy and landmark selection flying the 3D camera.
 */
@RunWith(Maps3DRobolectricTestRunner::class)
@Config(sdk = [34])
class MainActivity3DRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        )
    }

    @Test
    fun mainActivity_mountsMap3DViewWithHybridMode() {
        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        composeTestRule.onNodeWithTag("map_3d_view").assertExists().assertIsDisplayed()

        val map3DView = composeTestRule.activity.requireMap3DView()
        val map3D = map3DView.getMap3DBlocking()

        Maps3DTruth.assertThat(map3D).hasMapMode(Map3DMode.HYBRID)
        Maps3DTruth.assertThat(map3D).hasCameraCenterNear(
            Places3DMapManager.initialCamera.center.latitude,
            Places3DMapManager.initialCamera.center.longitude,
        )
    }

    @Test
    fun mainActivity_selectingLandmarkFliesCameraToLandmark() {
        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        val map3D = composeTestRule.activity.requireMap3DView().getMap3DBlocking()

        composeTestRule.onNodeWithText("Chautauqua Park").performClick()
        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        Maps3DTruth.assertThat(map3D).hasCameraCenterNear(39.9989, -105.2828)
        assertThat(map3D.getCamera()?.range).isEqualTo(Places3DMapManager.LANDMARK_RANGE_METERS)

        composeTestRule.onNodeWithContentDescription("Dismiss").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("Dismiss").assertDoesNotExist()
    }
}
