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
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import com.google.maps.android.testing.visual.BaseVisualTest
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Connected-device visual test for Places UI Kit 3D using [BaseVisualTest] hybrid
 * golden fallback and Gemini Vision semantic verification.
 */
@RunWith(AndroidJUnit4::class)
class PlacesUIKit3DVisualTest : BaseVisualTest() {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    )

    @Test
    fun verify3DMapAndLandmarkSheetRendering() = runBlocking {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        context.startActivity(intent)

        uiDevice.wait(Until.hasObject(By.pkg(context.packageName).depth(0)), 10_000)
        waitForMapRendering(timeoutSeconds = 5)

        val screenshot = captureScreenshot("places_uikit_3d_initial.png")
        val prompt = """
            Please act as a UI tester and analyze this screenshot of an Android 3D maps application.
            Verify the following criteria:
            1. Confirm that a 3D Google Map surface is rendered with a bottom sheet titled "Locations".
            2. Confirm that a "My Location" floating action button is visible in the upper-right area.
            3. Confirm that there are no error banners, blank crash dialogs, or ANRs.

            If all criteria are met, reply with "PASSED".
            If any criteria is not met, please detail the discrepancy.
        """.trimIndent()

        verifyScreenshotWithGoldenFallback(
            testName = "places_uikit_3d_initial",
            screenshotBitmap = screenshot,
            prompt = prompt,
        )
    }
}
