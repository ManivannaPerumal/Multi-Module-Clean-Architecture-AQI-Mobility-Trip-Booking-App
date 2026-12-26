package com.mvldev.assignment.di

import android.util.Log
import com.mvldev.assignment.data.mock.MockResponseInterceptor
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import okhttp3.Interceptor
import okhttp3.logging.HttpLoggingInterceptor
import javax.inject.Singleton

/**
 * Contributes [MockResponseInterceptor] into the mock OkHttp interceptor set used by
 * [NetworkModule]. Debug source set only.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DebugNetworkBindingsModule {
    /** Adds the mock interceptor to the books OkHttp client. */
    @Binds
    @IntoSet
    abstract fun bindMockInterceptor(impl: MockResponseInterceptor): Interceptor
}

/**
 * HTTP logging for debug. Live APIs (WAQI, BigDataCloud) get BODY logs on
 * [LiveNetwork]. Mock books client keeps BASIC logs.
 */
@Module
@InstallIn(SingletonComponent::class)
object DebugNetworkModule {
    private const val LIVE_HTTP_LOG_TAG = "OkHttp-Live"
    private const val MOCK_HTTP_LOG_TAG = "OkHttp-Mock"

    @Provides
    @IntoSet
    @Singleton
    fun provideMockLoggingInterceptor(): Interceptor =
        HttpLoggingInterceptor { message -> Log.d(MOCK_HTTP_LOG_TAG, message) }.apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

    @Provides
    @IntoSet
    @LiveNetwork
    @Singleton
    fun provideLiveLoggingInterceptor(): Interceptor =
        HttpLoggingInterceptor { message ->
            Log.d(LIVE_HTTP_LOG_TAG, redactSecrets(message))
        }.apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

    /** Keeps tokens/keys out of Logcat while still showing host, path, and body. */
    private fun redactSecrets(message: String): String =
        message
            .replace(Regex("([?&]token=)[^&\\s]+"), "$1***")
            .replace(Regex("([?&]key=)[^&\\s]+"), "$1***")
}
