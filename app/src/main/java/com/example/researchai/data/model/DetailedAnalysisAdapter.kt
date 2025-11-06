package com.example.researchai.data.model

import com.squareup.moshi.FromJson
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.ToJson

class DetailedAnalysisAdapter {

    @FromJson
    fun fromJson(reader: JsonReader): String {
        return when (reader.peek()) {
            JsonReader.Token.STRING -> reader.nextString()
            JsonReader.Token.BEGIN_OBJECT -> {
                // If it's an object, we'll read it as a map and convert it to a string
                val value = reader.readJsonValue() as? Map<*, *>
                // Try to find a meaningful value, otherwise just convert the whole object to a string
                value?.get("analysis")?.toString() ?: value?.toString() ?: "Invalid format for detailed analysis"
            }
            else -> {
                reader.skipValue()
                "Invalid format for detailed analysis"
            }
        }
    }

    @ToJson
    fun toJson(writer: JsonWriter, value: String?) {
        writer.value(value)
    }
}
