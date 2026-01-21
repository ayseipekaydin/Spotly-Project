package com.example.spotly.data.model

import com.google.gson.annotations.SerializedName

data class PlaceDetailsResponse(
    @SerializedName("result") val result: PlaceDetailsModel,
    @SerializedName("status") val status: String
)

data class PlaceDetailsModel(
    @SerializedName("editorial_summary") val editorialSummary: EditorialSummary?,
    @SerializedName("formatted_phone_number") val phoneNumber: String?,
    @SerializedName("opening_hours") val openingHours: OpeningHours?
)

data class EditorialSummary(
    @SerializedName("overview") val overview: String?
)

data class OpeningHours(
    @SerializedName("weekday_text") val weekdayText: List<String>?
)