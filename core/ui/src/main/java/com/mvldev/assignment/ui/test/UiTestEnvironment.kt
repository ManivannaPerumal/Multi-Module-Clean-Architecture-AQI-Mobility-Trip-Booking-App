package com.mvldev.assignment.ui.test

import android.app.ActivityManager
import android.os.Build

/**
 * True when running under Android instrumentation (or the device test harness).
 * Used to skip Play Services map tiles in Compose UI tests.
 */
fun isRunningInUiTest(): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
        ActivityManager.isRunningInUserTestHarness()
    ) {
        return true
    }
    return try {
        Class.forName("androidx.test.espresso.Espresso")
        true
    } catch (_: ClassNotFoundException) {
        false
    }
}
