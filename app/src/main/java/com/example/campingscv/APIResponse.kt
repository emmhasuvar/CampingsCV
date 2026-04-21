package com.example.campingscv

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ApiResponse(
    val success: Boolean,
    val result: ResultData
)

@JsonClass(generateAdapter = true)
data class ResultData(
    val records: List<CampingsInternet>
)
