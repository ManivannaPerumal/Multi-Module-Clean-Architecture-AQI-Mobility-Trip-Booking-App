package com.mvldev.assignment.data.remote

import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

/** Unit tests for [Throwable.toDataException]. */
class DataExceptionMapperTest {
    @Test
    fun `passes through an existing data exception`() {
        val original = DataException(FailureReason.NOT_FOUND)

        assertSame(original, original.toDataException())
    }

    @Test
    fun `maps http 404 to not found`() {
        val mapped = httpException(404).toDataException()

        assertEquals(FailureReason.NOT_FOUND, mapped.reason)
    }

    @Test
    fun `maps other http errors to network`() {
        val mapped = httpException(500).toDataException()

        assertEquals(FailureReason.NETWORK, mapped.reason)
    }

    @Test
    fun `maps io exceptions to network`() {
        val mapped = IOException("offline").toDataException()

        assertEquals(FailureReason.NETWORK, mapped.reason)
    }

    @Test
    fun `maps unexpected throwables to unknown`() {
        val mapped = IllegalStateException("boom").toDataException()

        assertEquals(FailureReason.UNKNOWN, mapped.reason)
    }

    private fun httpException(code: Int): HttpException {
        val body = "{}".toResponseBody("application/json".toMediaType())
        return HttpException(Response.error<Unit>(code, body))
    }
}
