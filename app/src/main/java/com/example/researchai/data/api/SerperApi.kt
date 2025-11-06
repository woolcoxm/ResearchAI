package com.example.researchai.data.api

import com.example.researchai.data.model.SerperResponse
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface SerperApi {
    @POST("search")
    @Headers("Content-Type: application/json")
    suspend fun search(
        @Body request: SerperRequest
    ): SerperResponse
}

data class SerperRequest(
    val q: String,
    val gl: String = "us",
    val hl: String = "en",
    val num: Int = 5
)
