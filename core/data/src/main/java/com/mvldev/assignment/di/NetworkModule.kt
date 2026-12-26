package com.mvldev.assignment.di

import com.mvldev.assignment.data.BuildConfig
import com.mvldev.assignment.data.remote.BooksApi
import com.mvldev.assignment.data.remote.GeocodeApi
import com.mvldev.assignment.data.remote.WaqiApi
import com.mvldev.assignment.data.remote.dto.AqiIndexAdapter
import com.squareup.moshi.Moshi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Declares optional [Interceptor] multibindings so debug can contribute mocks
 * and live HTTP logging without changing this module. Release builds receive empty sets.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkBindingsModule {
    @Multibinds
    abstract fun networkInterceptors(): Set<@JvmSuppressWildcards Interceptor>

    @Multibinds
    @LiveNetwork
    abstract fun liveNetworkInterceptors(): Set<@JvmSuppressWildcards Interceptor>
}

/**
 * Provides Retrofit, OkHttp, and Moshi. Interceptors are injected as a set so
 * mock/logging can be added in debug without touching repository or use-case code.
 *
 * WAQI and BigDataCloud use [LiveNetwork] OkHttp so debug mocks cannot swallow
 * live AQI or geocode calls. Debug builds attach HTTP logging to [LiveNetwork] only.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val TIMEOUT_SECONDS = 30L

    /** JSON parser used by Retrofit. Includes WAQI AQI number-or-"-" adapter. */
    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder()
        .add(AqiIndexAdapter())
        .build()

    /**
     * Mock OkHttp client used by [BooksApi].
     * @param interceptors debug mock/logging interceptors, or empty in release
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(
        interceptors: Set<@JvmSuppressWildcards Interceptor>
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        interceptors.forEach(builder::addInterceptor)
        return builder.build()
    }

    /**
     * Live client used by WAQI and BigDataCloud. Debug logging interceptors only —
     * never the mock interceptor.
     */
    @Provides
    @Singleton
    @LiveNetwork
    fun provideLiveOkHttpClient(
        @LiveNetwork interceptors: Set<@JvmSuppressWildcards Interceptor>
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        interceptors.forEach(builder::addInterceptor)
        return builder.build()
    }

    /** Retrofit client using [BuildConfig.BASE_URL] (dummy host when mocks intercept). */
    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        moshi: Moshi
    ): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    @Provides
    @Singleton
    @WaqiNetwork
    fun provideWaqiRetrofit(
        @LiveNetwork okHttpClient: OkHttpClient,
        moshi: Moshi
    ): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.WAQI_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    @Provides
    @Singleton
    @BigDataCloudNetwork
    fun provideBigDataCloudRetrofit(
        @LiveNetwork okHttpClient: OkHttpClient,
        moshi: Moshi
    ): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BDC_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    @Provides
    @Singleton
    fun provideBooksApi(retrofit: Retrofit): BooksApi =
        retrofit.create(BooksApi::class.java)

    @Provides
    @Singleton
    fun provideGeocodeApi(@BigDataCloudNetwork retrofit: Retrofit): GeocodeApi =
        retrofit.create(GeocodeApi::class.java)

    @Provides
    @Singleton
    fun provideWaqiApi(@WaqiNetwork retrofit: Retrofit): WaqiApi =
        retrofit.create(WaqiApi::class.java)
}
