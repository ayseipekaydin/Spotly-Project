package com.example.spotly.data.remote

import com.example.spotly.data.model.PlaceDetailsResponse
import com.example.spotly.data.model.PlacesResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("place/nearbysearch/json")
    suspend fun getNearbyPlaces(
        @Query("location") location: String,
        @Query("radius") radius: Int,
        @Query("type") type: String?,
        @Query("key") apiKey: String,
        @Query("keyword") keyword: String?
    ): PlacesResponse

    @GET("place/details/json")
    suspend fun getPlaceDetails(
        @Query("place_id") placeId: String,
        @Query("fields") fields: String = "editorial_summary,formatted_phone_number,opening_hours",
        @Query("key") apiKey: String
    ): PlaceDetailsResponse
}