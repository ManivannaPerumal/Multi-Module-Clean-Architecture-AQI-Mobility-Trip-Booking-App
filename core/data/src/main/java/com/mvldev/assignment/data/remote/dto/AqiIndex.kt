package com.mvldev.assignment.data.remote.dto

import com.squareup.moshi.FromJson
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.ToJson

/**
 * WAQI `aqi` JSON value: a number or the string `"-"`.
 */
data class AqiIndex(val value: Int?)

/** Moshi adapter for [AqiIndex]. */
class AqiIndexAdapter {
    @FromJson
    fun fromJson(reader: JsonReader): AqiIndex = AqiIndex(
        when (reader.peek()) {
            JsonReader.Token.NULL -> {
                reader.nextNull<Unit>()
                null
            }
            JsonReader.Token.STRING -> {
                val raw = reader.nextString()
                if (raw == UNKNOWN_AQI) null else raw.toIntOrNull()
            }
            JsonReader.Token.NUMBER -> reader.nextDouble().toInt()
            else -> {
                reader.skipValue()
                null
            }
        }
    )

    @ToJson
    fun toJson(writer: JsonWriter, value: AqiIndex?) {
        val aqi = value?.value
        if (aqi == null) {
            writer.value(UNKNOWN_AQI)
        } else {
            writer.value(aqi)
        }
    }

    private companion object {
        const val UNKNOWN_AQI = "-"
    }
}
