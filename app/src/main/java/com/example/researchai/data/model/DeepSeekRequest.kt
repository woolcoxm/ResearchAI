package com.example.researchai.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DeepSeekRequest(
    @Json(name = "model")
    val model: String = "deepseek-chat",
    @Json(name = "messages")
    val messages: List<Message>,
    @Json(name = "stream")
    val stream: Boolean = false,
    @Json(name = "max_tokens")
    val maxTokens: Int = 2048,
    @Json(name = "temperature")
    val temperature: Double = 0.7
)

@JsonClass(generateAdapter = true)
data class Message(
    @Json(name = "role")
    val role: String,
    @Json(name = "content")
    val content: String
)

@JsonClass(generateAdapter = true)
data class DeepSeekResponse(
    @Json(name = "id")
    val id: String,
    @Json(name = "object")
    val objectType: String,
    @Json(name = "created")
    val created: Long,
    @Json(name = "model")
    val model: String,
    @Json(name = "choices")
    val choices: List<Choice>,
    @Json(name = "usage")
    val usage: Usage?
)

@JsonClass(generateAdapter = true)
data class Choice(
    @Json(name = "index")
    val index: Int,
    @Json(name = "message")
    val message: Message,
    @Json(name = "finish_reason")
    val finishReason: String?
)

@JsonClass(generateAdapter = true)
data class Usage(
    @Json(name = "prompt_tokens")
    val promptTokens: Int,
    @Json(name = "completion_tokens")
    val completionTokens: Int,
    @Json(name = "total_tokens")
    val totalTokens: Int
)
