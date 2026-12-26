package com.mvldev.assignment.domain.usecase

import com.mvldev.assignment.domain.error.DataException
import com.mvldev.assignment.domain.error.FailureReason
import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.testing.FakeGeocodeRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for [LookupLocationUseCase] using [FakeGeocodeRepository]. */
class LookupLocationUseCaseTest {
    private val repository = FakeGeocodeRepository()
    private val useCase = LookupLocationUseCase(repository)

    @Test
    fun `returns the reverse-geocoded address`() = runTest {
        repository.address = "Orchard Road"

        val result = useCase(1.3, 103.8)

        assertEquals(LoadResult.Success("Orchard Road"), result)
        assertEquals(listOf(1.3 to 103.8), repository.requestedPoints)
    }

    @Test
    fun `maps data exceptions to load errors`() = runTest {
        repository.error = DataException(FailureReason.NETWORK)

        val result = useCase(1.3, 103.8)

        assertEquals(LoadResult.Error(FailureReason.NETWORK), result)
    }

    @Test
    fun `maps unexpected exceptions to unknown errors`() = runTest {
        repository.unexpectedError = IllegalStateException("boom")

        val result = useCase(1.3, 103.8)

        assertEquals(LoadResult.Error(FailureReason.UNKNOWN), result)
    }
}
