package com.example.spotly.data.model

import com.google.gson.annotations.SerializedName

data class PlacesResponse(
    @SerializedName("results") val results: List<GooglePlaceModel>,
    @SerializedName("status") val status: String
)

data class GooglePlaceModel(
    @SerializedName("place_id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("rating") val rating: Float?,
    @SerializedName("vicinity") val address: String,
    @SerializedName("geometry") val geometry: Geometry,
    @SerializedName("photos") val photos: List<PhotoModel>?,
    @SerializedName("types") val types: List<String>?
)

data class PhotoModel(
    @SerializedName("photo_reference") val photoReference: String
)

data class Geometry(
    @SerializedName("location") val location: LocationModel
)

data class LocationModel(
    val lat: Double,
    val lng: Double
)