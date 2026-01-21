package com.example.spotly.data.model

data class Place(
    val id: String,
    val name: String,
    val rating: Double?,
    val address: String?,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String,
    val isSaved: Boolean = false,
    val description: String = "No description available for this place."
)