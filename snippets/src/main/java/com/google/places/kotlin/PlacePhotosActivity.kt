// Copyright 2023 Google LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package com.google.places.kotlin

import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.common_ui.catalog.Complexity
import com.example.common_ui.catalog.Framework
import com.example.common_ui.catalog.Sample
import com.google.android.gms.common.api.ApiException
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FetchPlaceResponse
import com.google.android.libraries.places.api.net.FetchResolvedPhotoUriRequest
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.places.data.PlaceIdProvider
import com.google.places.databinding.ActivityPlacePhotosBinding

@Sample(
    id = "com.google.places.kotlin.PlacePhotosActivity",
    title = "Snippet: Place Photos",
    description = "DevSite documentation snippet for fetching Place Photos and resolving photo URIs.",
    category = "Documentation Snippets",
    complexity = Complexity.SNIPPET,
    tags = ["#snippet", "#photos", "#fetchresolvedphotouri"],
    apiCalls = [
        "Place.Field.PHOTO_METADATAS",
        "FetchResolvedPhotoUriRequest.builder(photoMetadata).setMaxWidth(500).setMaxHeight(300).build()",
        "PlacesClient.fetchResolvedPhotoUri(photoRequest)",
    ],
    purpose =
    "Canonical DevSite code snippet demonstrating how to retrieve PhotoMetadata from a Place and resolve a " +
        "photo URI via FetchResolvedPhotoUriRequest.",
    successCriteria = "• Activity launches cleanly and executes the Place Photos snippet.",
    failureIndicators = "• Crash on launch.",
    framework = Framework.KOTLIN_VIEWS,
)
class PlacePhotosActivity : AppCompatActivity() {

    private lateinit var placesClient: PlacesClient
    private lateinit var binding: ActivityPlacePhotosBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlacePhotosBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "$title (Kotlin)"

        placesClient = (application as MainApplication).getPlacesClient()

        binding.placePhotosButton.setOnClickListener { getPlacePhoto() }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun getPlacePhoto() {
        // [START maps_places_get_place_photos]
        // Define a Place ID.
        val placeId = PlaceIdProvider.getRandomPlaceId()

        // Specify fields. Requests for photos must always have the PHOTO_METADATAS field.
        val fields = listOf(Place.Field.PHOTO_METADATAS)

        // Get a Place object (this example uses fetchPlace(), but you can also use findCurrentPlace())
        val placeRequest = FetchPlaceRequest.newInstance(placeId, fields)

        placesClient.fetchPlace(placeRequest)
            .addOnSuccessListener { response: FetchPlaceResponse ->
                val place = response.place

                // Get the photo metadata.
                val metadata = place.photoMetadatas
                if (metadata == null || metadata.isEmpty()) {
                    Log.w(TAG, "No photo metadata.")
                    return@addOnSuccessListener
                }
                val photoMetadata = metadata.first()

                // Get the attribution text.
                val attributions = photoMetadata?.attributions

                binding.placePhotosAttributions.text = attributions

                // Create a FetchResolvedPhotoUriRequest.
                val photoRequest = FetchResolvedPhotoUriRequest.builder(photoMetadata)
                    .setMaxWidth(500) // Optional.
                    .setMaxHeight(300) // Optional.
                    .build()
                placesClient.fetchResolvedPhotoUri(photoRequest)
                    .addOnSuccessListener { fetchPhotoResponse ->
                        val photoUri = fetchPhotoResponse.uri
                        Glide.with(this)
                            .load(photoUri)
                            .into(binding.placePhotosResult)
                    }.addOnFailureListener { exception: Exception ->
                        if (exception is ApiException) {
                            Log.e(TAG, "Place not found: " + exception.message)
                            val statusCode = exception.statusCode
                            // TODO: Handle error with given status code.
                        }
                    }
            }
        // [END maps_places_get_place_photos]
    }

    companion object {
        private val TAG = PlacePhotosActivity::class.java.simpleName
    }
}
