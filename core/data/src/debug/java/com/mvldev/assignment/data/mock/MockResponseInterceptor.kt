package com.mvldev.assignment.data.mock

import android.content.Context
import com.mvldev.assignment.data.remote.dto.BookResponseDto
import com.squareup.moshi.Moshi
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import java.io.IOException
import java.util.Calendar
import java.util.concurrent.CopyOnWriteArrayList
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Debug-only OkHttp interceptor. `POST /books` echoes the request; `GET /books`
 * returns posted trips for that month. Other paths still map to `assets/mock/`.
 *
 * Never attached to the WAQI or BigDataCloud OkHttp clients.
 */
@Singleton
class MockResponseInterceptor @Inject constructor(
    @ApplicationContext context: Context
) : Interceptor {
    private val assetManager = context.assets
    private val moshi = Moshi.Builder().build()
    private val postedBooks = CopyOnWriteArrayList<PostedBook>()

    /**
     * `POST /books` echoes the request and attaches a distance-based price.
     * `GET /books` returns posted trips for the requested `year`/`month`.
     * Other paths serve `assets/mock/{path}.json`. Never calls `chain.proceed()`.
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath.trim('/')
        if (path == BOOKS_PATH) {
            return when {
                request.method.equals(HTTP_POST, ignoreCase = true) -> bookResponse(request)
                request.method.equals(HTTP_GET, ignoreCase = true) -> booksListResponse(request)
                else -> jsonResponse(request, HTTP_NOT_FOUND, NOT_FOUND_BODY)
            }
        }
        val assetPath = "mock/$path.json"
        val json = try {
            assetManager.open(assetPath).bufferedReader().use { it.readText() }
        } catch (_: IOException) {
            return jsonResponse(request, HTTP_NOT_FOUND, NOT_FOUND_BODY)
        }
        return jsonResponse(request, HTTP_OK, json)
    }

    private fun bookResponse(request: Request): Response {
        val body = readBody(request)
        val json = try {
            BookMockResponses.echo(
                requestJson = body,
                moshi = moshi,
                id = "${BookMockResponses.MOCK_BOOKING_ID}-${postedBooks.size + 1}"
            )
        } catch (_: Exception) {
            return jsonResponse(request, HTTP_BAD_REQUEST, BAD_REQUEST_BODY)
        }
        moshi.adapter(BookResponseDto::class.java).fromJson(json)?.let { dto ->
            val calendar = Calendar.getInstance()
            postedBooks += PostedBook(
                year = calendar.get(Calendar.YEAR),
                month = calendar.get(Calendar.MONTH) + 1,
                book = dto
            )
        }
        return jsonResponse(request, HTTP_OK, json)
    }

    private fun booksListResponse(request: Request): Response {
        val calendar = Calendar.getInstance()
        val year = request.url.queryParameter(YEAR_QUERY)?.toIntOrNull()
            ?: calendar.get(Calendar.YEAR)
        val month = request.url.queryParameter(MONTH_QUERY)?.toIntOrNull()
            ?: calendar.get(Calendar.MONTH) + 1
        val posted = postedBooks
            .filter { it.year == year && it.month == month }
            .map { it.book }
        val json = BookMockResponses.list(posted, moshi)
        return jsonResponse(request, HTTP_OK, json)
    }

    private fun readBody(request: Request): String {
        val body = request.body ?: return ""
        val buffer = Buffer()
        body.writeTo(buffer)
        return buffer.readUtf8()
    }

    private fun jsonResponse(
        request: okhttp3.Request,
        code: Int,
        body: String
    ): Response = Response.Builder()
        .request(request)
        .protocol(Protocol.HTTP_1_1)
        .code(code)
        .message(
            when (code) {
                HTTP_OK -> "OK"
                HTTP_BAD_REQUEST -> "Bad Request"
                else -> "Not Found"
            }
        )
        .body(body.toResponseBody(JSON_MEDIA_TYPE))
        .addHeader("content-type", JSON_CONTENT_TYPE)
        .build()

    private data class PostedBook(
        val year: Int,
        val month: Int,
        val book: BookResponseDto
    )

    private companion object {
        const val HTTP_OK = 200
        const val HTTP_BAD_REQUEST = 400
        const val HTTP_NOT_FOUND = 404
        const val HTTP_POST = "POST"
        const val HTTP_GET = "GET"
        const val BOOKS_PATH = "books"
        const val YEAR_QUERY = "year"
        const val MONTH_QUERY = "month"
        const val JSON_CONTENT_TYPE = "application/json"
        const val NOT_FOUND_BODY = """{"error":"Not found"}"""
        const val BAD_REQUEST_BODY = """{"error":"Bad request"}"""
        val JSON_MEDIA_TYPE = JSON_CONTENT_TYPE.toMediaType()
    }
}
