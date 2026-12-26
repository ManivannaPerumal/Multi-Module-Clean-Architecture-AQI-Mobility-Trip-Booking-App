package com.mvldev.assignment.data.repository

import com.mvldev.assignment.data.remote.BooksApi
import com.mvldev.assignment.data.remote.dto.BookRequestDto
import com.mvldev.assignment.data.remote.dto.toBookLocationDto
import com.mvldev.assignment.data.remote.dto.toDomain
import com.mvldev.assignment.data.remote.toDataException
import com.mvldev.assignment.di.IoDispatcher
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.repository.BookingRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Retrofit-backed [BookingRepository]. Mapping and error translation stay here so
 * use cases never depend on DTOs or HTTP exceptions.
 */
@Singleton
class BookingRepositoryImpl @Inject constructor(
    private val booksApi: BooksApi,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : BookingRepository {
    private val _latest = MutableStateFlow<Booking?>(null)
    override val latest: StateFlow<Booking?> = _latest.asStateFlow()

    override suspend fun create(pointA: SavedLocation, pointB: SavedLocation): Booking =
        withContext(ioDispatcher) {
            runCatching {
                val response = booksApi.createBook(
                    BookRequestDto(
                        a = pointA.toBookLocationDto(),
                        b = pointB.toBookLocationDto()
                    )
                )
                response.toDomain().also { _latest.value = it }
            }.getOrElse { throw it.toDataException() }
        }

    override suspend fun getBooks(year: Int, month: Int): List<Booking> =
        withContext(ioDispatcher) {
            runCatching {
                booksApi.getBooks(year, month).map { it.toDomain() }
            }.getOrElse { throw it.toDataException() }
        }
}
