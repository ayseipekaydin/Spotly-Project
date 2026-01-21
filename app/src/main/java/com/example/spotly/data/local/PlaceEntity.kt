package com.example.spotly.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class PlaceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val rating: Double?,
    val address: String?,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String
)