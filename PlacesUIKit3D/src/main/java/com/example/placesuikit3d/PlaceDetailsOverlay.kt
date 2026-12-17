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

import android.util.Log
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.FragmentContainerView
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.commit
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.PlaceDetailsCompactFragment
import com.google.android.libraries.places.widget.PlaceLoadListener
import com.google.android.libraries.places.widget.model.Orientation

private const val TAG = "PlaceDetailsOverlay"

/**
 * Displays a [PlaceDetailsCompactFragment] inside a rounded overlay card anchored above the
 * bottom sheet, with a dismiss button.
 *
 * @param placeId Places API identifier of the place to load and display.
 * @param supportFragmentManager FragmentManager hosting the embedded [PlaceDetailsCompactFragment].
 * @param onDismiss Callback invoked when the user clicks the dismiss button.
 * @param modifier Modifier applied to the overlay container.
 */
@Composable
fun PlaceDetailsOverlay(
    placeId: String,
    supportFragmentManager: FragmentManager,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerId = remember { View.generateViewId() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 400.dp)
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium),
    ) {
        AndroidView(
            factory = { ctx ->
                FragmentContainerView(ctx).apply {
                    id = containerId
                }
            },
            update = { view ->
                val fragment =
                    supportFragmentManager.findFragmentById(containerId) as? PlaceDetailsCompactFragment
                if (fragment == null) {
                    val newFragment = PlaceDetailsCompactFragment.newInstance(
                        PlaceDetailsCompactFragment.ALL_CONTENT,
                        Orientation.VERTICAL,
                        R.style.CustomizedPlaceDetailsTheme,
                    ).apply {
                        setPlaceLoadListener(object : PlaceLoadListener {
                            override fun onSuccess(place: Place) {
                                Log.d(TAG, "Place loaded: ${place.id}")
                            }

                            override fun onFailure(e: Exception) {
                                Log.e(TAG, "Place failed to load for ID: $placeId", e)
                            }
                        })
                    }
                    supportFragmentManager.commit {
                        replace(containerId, newFragment)
                    }
                    view.tag = placeId
                    view.post { newFragment.loadWithPlaceId(placeId) }
                } else {
                    val currentlyLoaded = view.tag as? String
                    if (currentlyLoaded != placeId) {
                        view.tag = placeId
                        fragment.loadWithPlaceId(placeId)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        FloatingActionButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_close),
                contentDescription = "Dismiss",
            )
        }
    }

    DisposableEffect(containerId) {
        onDispose {
            if (!supportFragmentManager.isDestroyed) {
                supportFragmentManager.findFragmentById(containerId)?.let {
                    supportFragmentManager.commit(allowStateLoss = true) {
                        remove(it)
                    }
                }
            }
        }
    }
}
