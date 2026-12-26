package com.mvldev.assignment.data.remote.dto

import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Unit tests for [AqiIndexAdapter] number-or-"-" JSON. */
class AqiIndexAdapterTest {
    private val adapter = AqiIndexAdapter()

    @Test
    fun `reads a numeric aqi`() {
        assertEquals(80, adapter.fromJson(reader("80")).value)
    }

    @Test
    fun `reads dash as unknown`() {
        assertNull(adapter.fromJson(reader("\"-\"")).value)
    }

    @Test
    fun `reads null as unknown`() {
        assertNull(adapter.fromJson(reader("null")).value)
    }

    @Test
    fun `writes a numeric aqi`() {
        assertEquals("42", write(AqiIndex(42)))
    }

    @Test
    fun `writes unknown aqi as dash`() {
        assertEquals("\"-\"", write(AqiIndex(null)))
        assertEquals("\"-\"", write(null))
    }

    private fun reader(json: String): JsonReader = JsonReader.of(Buffer().writeUtf8(json))

    private fun write(value: AqiIndex?): String {
        val buffer = Buffer()
        JsonWriter.of(buffer).use { writer ->
            adapter.toJson(writer, value)
        }
        return buffer.readUtf8()
    }
}
