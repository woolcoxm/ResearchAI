package com.example.researchai.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ResearchReport(
    @Json(name = "summary")
    val summary: String,
    @Json(name = "key_points")
    val keyPoints: List<String>,
    @Json(name = "detailed_analysis")
    val detailedAnalysis: String
)
