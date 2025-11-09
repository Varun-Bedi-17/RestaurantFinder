package com.example.restrauntfinder.data.api.models

import com.google.gson.annotations.SerializedName

data class PlacesResponse(
    val results: List<PlaceResult>?,
    val context: Any? = null
)

data class PlaceResult(
    @SerializedName("fsq_place_id")
    val fsqId: String,
    val name: String,
    val location: PlaceLocation?,
    val categories: List<Category>?,
    val latitude: Double?,
    val longitude: Double?,
    val distance: Int?,
    val rating: Double?
)

data class PlaceLocation(
    @SerializedName("formatted_address")
    val formattedAddress: String?
)

data class Category(val name: String, val icon: Photo)

data class Photo(val prefix: String, val suffix: String) {
    fun url(size: String = "bg_64") = "$prefix$size$suffix"
}
