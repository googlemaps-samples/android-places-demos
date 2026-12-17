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

package com.example.placedetailscompose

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
 * Connected-device visual test for Place Details Compose using [BaseVisualTest] hybrid
 * golden fallback and Gemini Vision semantic verification.
 */
@RunWith(AndroidJUnit4::class)
class PlaceDetailsComposeVisualTest : BaseVisualTest() {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    )

    @Test
    fun verifyMapScreenInitialRendering() = runBlocking {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        context.startActivity(intent)

        uiDevice.wait(Until.hasObject(By.pkg(context.packageName).depth(0)), 10_000)
        waitForMapRendering(timeoutSeconds = 5)

        val screenshot = captureScreenshot("place_details_compose_initial.png")
        val prompt = """
            Please act as a UI tester and analyze this screenshot of an Android application.
            Verify the following criteria:
            1. Confirm that the application displays a full-screen Google Map surface.
            2. Confirm that a settings floating action button or map UI controls are visible without clipping.
            3. Confirm that there are no error banners, crash dialogs, or ANRs.

            If all criteria are met, reply with "PASSED".
            If any criteria is not met, please detail the discrepancy.
        """.trimIndent()

        verifyScreenshotWithGoldenFallback(
            testName = "place_details_compose_initial",
            screenshotBitmap = screenshot,
            prompt = prompt,
        )
    }
}
