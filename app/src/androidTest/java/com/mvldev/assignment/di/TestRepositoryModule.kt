package com.mvldev.assignment.di

import com.mvldev.assignment.domain.repository.AirQualityRepository
import com.mvldev.assignment.domain.repository.BookingRepository
import com.mvldev.assignment.domain.repository.DeviceLocationProvider
import com.mvldev.assignment.domain.repository.GeocodeRepository
import com.mvldev.assignment.domain.repository.LocationCacheRepository
import com.mvldev.assignment.domain.repository.TripSelectionRepository
import com.mvldev.assignment.testing.FakeAirQualityRepository
import com.mvldev.assignment.testing.FakeBookingRepository
import com.mvldev.assignment.testing.FakeDeviceLocationProvider
import com.mvldev.assignment.testing.FakeGeocodeRepository
import com.mvldev.assignment.testing.FakeLocationCacheRepository
import com.mvldev.assignment.testing.FakeTripSelectionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/**
 * Replaces [RepositoryModule] in instrumented tests with in-memory fakes so
 * UI flows do not hit WAQI, geocode, or Play Services location.
 */
@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [RepositoryModule::class]
)
object TestRepositoryModule {
    @Provides
    @Singleton
    fun provideFakeBookingRepository(): FakeBookingRepository = FakeBookingRepository()

    @Provides
    @Singleton
    fun provideBookingRepository(fake: FakeBookingRepository): BookingRepository = fake

    @Provides
    @Singleton
    fun provideFakeAirQualityRepository(): FakeAirQualityRepository = FakeAirQualityRepository()

    @Provides
    @Singleton
    fun provideAirQualityRepository(fake: FakeAirQualityRepository): AirQualityRepository = fake

    @Provides
    @Singleton
    fun provideFakeGeocodeRepository(): FakeGeocodeRepository = FakeGeocodeRepository()

    @Provides
    @Singleton
    fun provideGeocodeRepository(fake: FakeGeocodeRepository): GeocodeRepository = fake

    @Provides
    @Singleton
    fun provideFakeLocationCacheRepository(): FakeLocationCacheRepository =
        FakeLocationCacheRepository()

    @Provides
    @Singleton
    fun provideLocationCacheRepository(
        fake: FakeLocationCacheRepository
    ): LocationCacheRepository = fake

    @Provides
    @Singleton
    fun provideFakeTripSelectionRepository(): FakeTripSelectionRepository =
        FakeTripSelectionRepository()

    @Provides
    @Singleton
    fun provideTripSelectionRepository(
        fake: FakeTripSelectionRepository
    ): TripSelectionRepository = fake

    @Provides
    @Singleton
    fun provideFakeDeviceLocationProvider(): FakeDeviceLocationProvider =
        FakeDeviceLocationProvider()

    @Provides
    @Singleton
    fun provideDeviceLocationProvider(fake: FakeDeviceLocationProvider): DeviceLocationProvider =
        fake
}
