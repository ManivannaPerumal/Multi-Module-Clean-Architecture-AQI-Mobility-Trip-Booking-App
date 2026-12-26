package com.mvldev.assignment.di

import com.mvldev.assignment.data.location.FusedDeviceLocationProvider
import com.mvldev.assignment.data.repository.AirQualityRepositoryImpl
import com.mvldev.assignment.data.repository.BookingRepositoryImpl
import com.mvldev.assignment.data.repository.GeocodeRepositoryImpl
import com.mvldev.assignment.data.repository.LocationCacheRepositoryImpl
import com.mvldev.assignment.data.repository.TripSelectionRepositoryImpl
import com.mvldev.assignment.domain.repository.AirQualityRepository
import com.mvldev.assignment.domain.repository.BookingRepository
import com.mvldev.assignment.domain.repository.DeviceLocationProvider
import com.mvldev.assignment.domain.repository.GeocodeRepository
import com.mvldev.assignment.domain.repository.LocationCacheRepository
import com.mvldev.assignment.domain.repository.TripSelectionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds data-layer repository implementations to domain interfaces so
 * ViewModels and use cases never depend on Retrofit types.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindBookingRepository(impl: BookingRepositoryImpl): BookingRepository

    @Binds
    @Singleton
    abstract fun bindAirQualityRepository(impl: AirQualityRepositoryImpl): AirQualityRepository

    @Binds
    @Singleton
    abstract fun bindGeocodeRepository(impl: GeocodeRepositoryImpl): GeocodeRepository

    @Binds
    @Singleton
    abstract fun bindLocationCacheRepository(impl: LocationCacheRepositoryImpl): LocationCacheRepository

    @Binds
    @Singleton
    abstract fun bindTripSelectionRepository(impl: TripSelectionRepositoryImpl): TripSelectionRepository

    @Binds
    @Singleton
    abstract fun bindDeviceLocationProvider(impl: FusedDeviceLocationProvider): DeviceLocationProvider
}
