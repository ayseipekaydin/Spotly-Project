package com.example.spotly.data.repository

import com.example.spotly.data.model.PlaceDetailsResponse
import com.example.spotly.data.model.PlacesResponse
import com.example.spotly.data.remote.ApiService

class PlaceRepository(private val apiService: ApiService) {

    suspend fun getNearbyPlaces(
        location: String,
        radius: Int,
        type: String?,
        apiKey: String,
        keyword: String? = null
    ): PlacesResponse {
        return apiService.getNearbyPlaces(location, radius, type, apiKey, keyword)
    }

    suspend fun getPlaceDetails(
        placeId: String,
        apiKey: String
    ): PlaceDetailsResponse {
        return apiService.getPlaceDetails(placeId = placeId, apiKey = apiKey)
    }
}