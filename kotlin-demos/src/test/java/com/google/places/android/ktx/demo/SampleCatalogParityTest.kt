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

import com.example.common_ui.catalog.Framework
import com.example.common_ui.catalog.Sample
import com.example.common_ui.catalog.SampleCatalogRegistry
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

/**
 * Verifies parity between [SampleCatalogRegistry.SAMPLES] and `@Sample` annotations:
 * 1. Reflectively checks every `:kotlin-demos` Compose activity referenced by the registry.
 * 2. Scans the source files across all 7 app modules for every `(SampleItem, Framework)` entry
 *    in [SampleCatalogRegistry.SAMPLES] so new samples in any module stay in sync.
 */
class SampleCatalogParityTest {

    @Test
    fun kotlinDemosComposeEntries_matchSampleAnnotationsViaReflection() {
        val kotlinDemosEntries = SampleCatalogRegistry.SAMPLES.filter {
            it.composeActivity?.startsWith(KOTLIN_DEMOS_PACKAGE_PREFIX) == true
        }
        assertThat(kotlinDemosEntries).isNotEmpty()

        for (entry in kotlinDemosEntries) {
            val className = requireNotNull(entry.composeActivity)
            val activityClass = Class.forName(className)
            val annotation = activityClass.getAnnotation(Sample::class.java)
            assertThat(annotation).isNotNull()
            assertThat(annotation!!.id).isEqualTo(entry.id)
            assertThat(annotation.title).isEqualTo(entry.title)
            assertThat(annotation.category).isEqualTo(entry.category)
            assertThat(annotation.framework).isEqualTo(Framework.KOTLIN_COMPOSE)
        }
    }

    @Test
    fun allRegistryEntriesAcrossAllModules_matchSampleAnnotationsInSource() {
        val repoRoot = File("..").canonicalFile
        assertThat(File(repoRoot, "settings.gradle.kts").exists()).isTrue()

        val verifiedFiles = mutableSetOf<File>()
        for (entry in SampleCatalogRegistry.SAMPLES) {
            for (framework in Framework.entries) {
                val activityFqcn = entry.getActivityForFramework(framework) ?: continue
                val sourceFile = resolveSourceFile(repoRoot, activityFqcn, framework)
                assertThat(sourceFile.exists()).isTrue()

                val sourceText = sourceFile.readText()
                val sampleStart = sourceText.indexOf("@Sample(")
                assertThat(sampleStart).isAtLeast(0)
                val annotationBlock = sourceText.substring(sampleStart)

                val annotatedId = extractQuotedField(annotationBlock, "id")
                val annotatedTitle = extractQuotedField(annotationBlock, "title")
                val annotatedCategory = extractQuotedField(annotationBlock, "category")
                val annotatedFramework = extractFrameworkField(annotationBlock)

                // A single Compose activity may serve multiple related registry entries;
                // verify its @Sample metadata matches its primary registered entry and category.
                val primaryEntry = SampleCatalogRegistry.findById(annotatedId)
                assertThat(primaryEntry).isNotNull()
                assertThat(annotatedTitle).isEqualTo(primaryEntry!!.title)
                assertThat(annotatedCategory).isEqualTo(primaryEntry.category)
                assertThat(annotatedCategory).isEqualTo(entry.category)
                assertThat(annotatedFramework).isEqualTo(framework.name)
                verifiedFiles.add(sourceFile.canonicalFile)
            }
        }

        // Also ensure no @Sample-annotated activity in any of the 7 app modules is missing from the registry.
        val allAnnotatedFiles = APP_MODULES
            .map { File(repoRoot, "$it/src/main/java") }
            .filter { it.isDirectory }
            .flatMap { dir ->
                dir.walkTopDown()
                    .filter { it.isFile && (it.extension == "kt" || it.extension == "java") }
                    .filter { it.readText().contains("@Sample(") }
                    .map { it.canonicalFile }
                    .toList()
            }
            .toSet()

        assertThat(verifiedFiles).containsExactlyElementsIn(allAnnotatedFiles)
        assertThat(verifiedFiles.size).isAtLeast(40)
    }

    private fun resolveSourceFile(repoRoot: File, activityFqcn: String, framework: Framework): File {
        val moduleDir = when {
            activityFqcn.startsWith("com.example.placesdemo.") && framework == Framework.JAVA_VIEWS -> "demo-java"
            activityFqcn.startsWith("com.example.placesdemo.") -> "demo-kotlin"
            activityFqcn.startsWith("com.example.placedetailsuikit.") -> "PlaceDetailsUIKit"
            activityFqcn.startsWith("com.example.placedetailscompose.") -> "PlaceDetailsCompose"
            activityFqcn.startsWith("com.example.placesuikit3d.") -> "PlacesUIKit3D"
            activityFqcn.startsWith(KOTLIN_DEMOS_PACKAGE_PREFIX) -> "kotlin-demos"
            activityFqcn.startsWith("com.google.places.") -> "snippets"
            else -> error("Unmapped module for activity: $activityFqcn")
        }
        val relPath = activityFqcn.replace('.', File.separatorChar)
        val ext = if (framework == Framework.JAVA_VIEWS) "java" else "kt"
        return File(repoRoot, "$moduleDir/src/main/java/$relPath.$ext")
    }

    private fun extractQuotedField(annotationBlock: String, fieldName: String): String? {
        val regex = Regex("""\b$fieldName\s*=\s*"([^"]+)"""")
        return regex.find(annotationBlock)?.groupValues?.get(1)
    }

    private fun extractFrameworkField(annotationBlock: String): String? {
        val regex = Regex("""\bframework\s*=\s*Framework\.(\w+)""")
        return regex.find(annotationBlock)?.groupValues?.get(1)
    }

    companion object {
        private const val KOTLIN_DEMOS_PACKAGE_PREFIX = "com.google.places.android.ktx.demo."
        private val APP_MODULES = listOf(
            "demo-kotlin",
            "demo-java",
            "PlaceDetailsUIKit",
            "PlaceDetailsCompose",
            "PlacesUIKit3D",
            "kotlin-demos",
            "snippets",
        )
    }
}
