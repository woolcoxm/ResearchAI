package com.example.researchai.data.model

import com.squareup.moshi.FromJson
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.ToJson

class KeyPointsAdapter {

    @FromJson
    fun fromJson(reader: JsonReader): List<String> {
        // If the LLM returns an object instead of an array, handle it gracefully.
        if (reader.peek() != JsonReader.Token.BEGIN_ARRAY) {
            val value = reader.readJsonValue()
            return listOf(value?.toString() ?: "Invalid format for key points")
        }

        val keyPoints = mutableListOf<String>()
        reader.beginArray()
        while (reader.hasNext()) {
            when (reader.peek()) {
                JsonReader.Token.STRING -> keyPoints.add(reader.nextString())
                JsonReader.Token.BEGIN_OBJECT -> {
                    // Handle cases like {"point": "text"}
                    val value = reader.readJsonValue() as? Map<*, *>
                    keyPoints.add(value?.get("point")?.toString() ?: value?.toString() ?: "")
                }
                else -> reader.skipValue()
            }
        }
        reader.endArray()
        return keyPoints
    }

    @ToJson
    fun toJson(writer: JsonWriter, value: List<String>?) {
        // Not needed for this use case
    }
}
