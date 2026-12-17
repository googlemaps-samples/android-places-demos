// Copyright 2025 Google LLC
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
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.placesuikit3d.ui.theme.PlacesUIKit3DTheme
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps3d.GoogleMap3D
import com.google.android.gms.maps3d.Map3DInitConfig
import com.google.android.gms.maps3d.Map3DView
import com.google.android.gms.maps3d.OnMap3DViewReadyCallback
import com.google.android.gms.maps3d.model.Map3DMode
import kotlinx.coroutines.launch

/**
 * The main activity for the 3D map demo.
 *
 * This activity demonstrates how to integrate the Places UI Kit with a 3D map view using Jetpack Compose.
 * It handles map initialization, landmark selection, and displaying place details.
 */
class MainActivity :
    AppCompatActivity(),
    OnMap3DViewReadyCallback {
    private val TAG = this::class.java.simpleName

    private val mapManager = Places3DMapManager { placeId ->
        Log.d(TAG, "Map clicked: placeId=$placeId")
        viewModel.setSelectedPlaceId(placeId)
    }

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var requestPermissionLauncher: ActivityResultLauncher<Array<String>>
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestPermissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
                if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                ) {
                    fetchLastLocation()
                } else {
                    Toast.makeText(
                        this,
                        "Location permission denied. Showing default location.",
                        Toast.LENGTH_SHORT,
                    ).show()
                    mapManager.moveToDefaultLocation()
                }
            }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            PlacesUIKit3DTheme {
                MainScreen()
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MainScreen() {
        val landmarks = viewModel.landmarks
        val selectedPlaceId by viewModel.placeId.collectAsState()
        val scope = rememberCoroutineScope()
        val scaffoldState = rememberBottomSheetScaffoldState(
            bottomSheetState = rememberStandardBottomSheetState(
                initialValue = SheetValue.PartiallyExpanded,
            ),
        )

        Box(modifier = Modifier.fillMaxSize()) {
            BottomSheetScaffold(
                scaffoldState = scaffoldState,
                sheetPeekHeight = 120.dp,
                sheetContent = {
                    LandmarkList(
                        landmarks = landmarks,
                        onLandmarkClick = { landmark ->
                            viewModel.selectLandmark(landmark)
                            mapManager.flyToLandmark(landmark)
                            scope.launch {
                                scaffoldState.bottomSheetState.partialExpand()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.6f),
                    )
                },
            ) { _ ->
                // Map occupies full screen, ignoring scaffold padding
                Box(modifier = Modifier.fillMaxSize()) {
                    MapViewContainer()

                    FloatingActionButton(
                        onClick = { fetchLastLocation() },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 48.dp, end = 16.dp),
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = "My Location")
                    }
                }
            }

            // Overlay stays on top of the scaffold (outer Box)
            if (!selectedPlaceId.isNullOrEmpty()) {
                PlaceDetailsOverlay(
                    placeId = selectedPlaceId!!,
                    supportFragmentManager = supportFragmentManager,
                    onDismiss = { viewModel.setSelectedPlaceId(null) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        // Anchor above the bottom sheet peek height (120dp + 16dp margin)
                        .padding(bottom = 136.dp, start = 16.dp, end = 16.dp),
                )
            }
        }
    }

    @Composable
    fun MapViewContainer() {
        val context = LocalContext.current
        val lifecycleOwner = LocalLifecycleOwner.current

        val map3DView = remember {
            Map3DView(
                context,
                Map3DInitConfig.create(mapMode = Map3DMode.HYBRID),
            ).apply {
                getMap3DViewAsync(this@MainActivity)
            }
        }

        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_CREATE -> map3DView.onCreate(null)
                    Lifecycle.Event.ON_RESUME -> map3DView.onResume()
                    Lifecycle.Event.ON_PAUSE -> map3DView.onPause()
                    Lifecycle.Event.ON_DESTROY -> map3DView.onDestroy()
                    else -> {}
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        AndroidView(
            factory = { map3DView },
            modifier = Modifier
                .fillMaxSize()
                .testTag("map_3d_view"),
        )
    }

    override fun onMap3DViewReady(googleMap3D: GoogleMap3D) {
        mapManager.attachMap(googleMap3D)

        if (isLocationPermissionGranted()) {
            fetchLastLocation()
        } else {
            requestLocationPermissions()
        }
    }

    private fun isLocationPermissionGranted(): Boolean =
        ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    private fun requestLocationPermissions() {
        requestPermissionLauncher.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
        )
    }

    @SuppressLint("MissingPermission")
    private fun fetchLastLocation() {
        if (isLocationPermissionGranted()) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    mapManager.flyToLocation(it.latitude, it.longitude, it.altitude)
                } ?: mapManager.moveToDefaultLocation()
            }.addOnFailureListener { mapManager.moveToDefaultLocation() }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mapManager.detach()
    }

    override fun onError(error: Exception) {
        Log.e(TAG, "Error loading map", error)
        super.onError(error)
    }
}
