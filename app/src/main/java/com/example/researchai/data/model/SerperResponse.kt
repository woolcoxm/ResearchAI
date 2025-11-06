package com.example.researchai.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SerperResponse(
    @Json(name = "searchParameters")
    val searchParameters: SearchParameters,
    @Json(name = "organic")
    val organic: List<OrganicResult>
)

@JsonClass(generateAdapter = true)
data class SearchParameters(
    @Json(name = "q")
    val query: String,
    @Json(name = "gl")
    val country: String? = null,
    @Json(name = "hl")
    val language: String? = null
)

@JsonClass(generateAdapter = true)
data class OrganicResult(
    @Json(name = "title")
    val title: String,
    @Json(name = "link")
    val link: String,
    @Json(name = "snippet")
    val snippet: String,
    @Json(name = "position")
    val position: Int
)
