package com.example.campingscv

import retrofit2.http.GET
import retrofit2.http.Query

interface SimpleService {

    @GET("datastore_search")
    suspend fun allData(
        @Query("id") id: String,
        @Query("limit") limit: Int = 5000
    ): ApiResponse
}