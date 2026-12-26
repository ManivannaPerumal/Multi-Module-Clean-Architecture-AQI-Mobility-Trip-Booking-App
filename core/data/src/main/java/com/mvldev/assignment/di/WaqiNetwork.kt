package com.mvldev.assignment.di

import javax.inject.Qualifier

/** Qualifier for OkHttp with no mock interceptors (live WAQI + BigDataCloud). */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class LiveNetwork

/** Qualifier for the WAQI Retrofit client. */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class WaqiNetwork

/** Qualifier for the BigDataCloud reverse-geocode Retrofit client. */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class BigDataCloudNetwork
