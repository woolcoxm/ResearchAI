package com.example.researchai.data.api

import com.example.researchai.data.model.DeepSeekRequest
import com.example.researchai.data.model.DeepSeekResponse
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface DeepSeekApi {
    @POST("chat/completions")
    @Headers("Content-Type: application/json")
    suspend fun chatCompletions(
        @Body request: DeepSeekRequest
    ): DeepSeekResponse
}
