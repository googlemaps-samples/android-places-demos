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

package com.example.placedetailsuikit

import com.example.placedetailsuikit.compact.ContentSelectionViewModel
import com.example.placedetailsuikit.compact.getDisplayName
import com.example.placedetailsuikit.full.FullContentSelectionViewModel
import com.example.placedetailsuikit.full.getDisplayName
import com.google.android.libraries.places.widget.PlaceDetailsCompactFragment
import com.google.android.libraries.places.widget.PlaceDetailsFragment
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [ContentSelectionViewModel] and [FullContentSelectionViewModel].
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ContentSelectionViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun compactViewModel_initializesStandardContentAndTogglesSelection() {
        val viewModel = ContentSelectionViewModel()
        val initialSelected = viewModel.selectedContent.value
        val initialUnselected = viewModel.unselectedContent.value

        assertThat(initialSelected.map { it.content })
            .containsExactlyElementsIn(PlaceDetailsCompactFragment.STANDARD_CONTENT)
        assertThat(initialSelected.size + initialUnselected.size)
            .isEqualTo(PlaceDetailsCompactFragment.Content.entries.size)

        val firstSelected = initialSelected.first()
        viewModel.toggleSelection(firstSelected)

        assertThat(viewModel.selectedContent.value.map { it.content })
            .doesNotContain(firstSelected.content)
        assertThat(viewModel.unselectedContent.value.map { it.content })
            .contains(firstSelected.content)

        // Toggle back
        val movedItem = viewModel.unselectedContent.value.first { it.content == firstSelected.content }
        viewModel.toggleSelection(movedItem)
        assertThat(viewModel.selectedContent.value.map { it.content })
            .contains(firstSelected.content)
    }

    @Test
    fun fullViewModel_initializesStandardContentAndTogglesSelection() {
        val viewModel = FullContentSelectionViewModel()
        val initialSelected = viewModel.selectedContent.value
        val initialUnselected = viewModel.unselectedContent.value

        assertThat(initialSelected.map { it.content })
            .containsExactlyElementsIn(PlaceDetailsFragment.STANDARD_CONTENT)
        assertThat(initialSelected.size + initialUnselected.size)
            .isEqualTo(PlaceDetailsFragment.Content.entries.size)

        val firstSelected = initialSelected.first()
        viewModel.toggleSelection(firstSelected)

        assertThat(viewModel.selectedContent.value.map { it.content })
            .doesNotContain(firstSelected.content)
        assertThat(viewModel.unselectedContent.value.map { it.content })
            .contains(firstSelected.content)

        viewModel.selectedPlaceId = "place_sydney"
        assertThat(viewModel.selectedPlaceId).isEqualTo("place_sydney")
    }

    @Test
    fun contentDisplayName_formatsEnumNamesReadable() {
        assertThat(PlaceDetailsCompactFragment.Content.RATING.getDisplayName()).isEqualTo("Rating")
        assertThat(PlaceDetailsFragment.Content.REVIEWS.getDisplayName()).isEqualTo("Reviews")
    }
}
