package com.example.restrauntfinder.data.api

import com.example.restrauntfinder.data.api.models.PlacesResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
import retrofit2.http.Url

interface PlacesApi {
    @GET("places/search")
    suspend fun searchPlaces(
        @Header("Authorization") apiKey: String = APIUtils.API_KEY,
        @Header("X-Places-Api-Version") version: String = APIUtils.API_VERSION,
        @Query("ll") latLng: String, // Format: "latitude,longitude"
        @Query("radius") radius: Int = 5000, // Radius in meters
        @Query("fsq_category_ids") categories: String = "4d4b7105d754a06374d81259", // Restaurant category
        @Query("limit") limit: Int = 20
    ): Response<PlacesResponse>

    @GET
    suspend fun searchNextPage(
        @Header("Authorization") apiKey: String = APIUtils.API_KEY,
        @Header("X-Places-Api-Version") version: String = APIUtils.API_VERSION,
        @Url nextPageUrl: String
    ): Response<PlacesResponse>
}