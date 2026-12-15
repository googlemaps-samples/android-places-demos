/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.places.android.ktx.demo

import com.example.common_ui.catalog.Sample
import com.example.common_ui.catalog.SampleCatalogRegistry
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * Verifies that every `@Sample`-annotated activity in `:kotlin-demos` stays in sync with
 * [SampleCatalogRegistry] (`id`, `title`, `category`, and `composeActivity` mapping).
 */
class SampleCatalogParityTest {

    private val annotatedActivities = listOf(
        AutocompleteDemoActivity::class.java,
        PlacesTextAndNearbySearchDemoActivity::class.java,
        PlacesSearchDemoActivity::class.java,
        PlacesPhotoDemoActivity::class.java,
    )

    @Test
    fun sampleAnnotationsMatchCatalogRegistryEntries() {
        for (activityClass in annotatedActivities) {
            val annotation = activityClass.getAnnotation(Sample::class.java)
            assertThat(annotation).isNotNull()
            val entry = SampleCatalogRegistry.findById(annotation!!.id)
            assertThat(entry).isNotNull()
            assertThat(entry!!.title).isEqualTo(annotation.title)
            assertThat(entry.category).isEqualTo(annotation.category)
            assertThat(entry.composeActivity).isEqualTo(activityClass.name)
        }
    }
}
