package com.mvldev.assignment

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point. [HiltAndroidApp] generates the root dependency graph
 * used by [MainActivity] and all `@HiltViewModel` screens.
 */
@HiltAndroidApp
class AndroidApp : Application()
