package com.mvldev.assignment.ui.theme

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.core.view.WindowCompat
import com.mvldev.assignment.core.ui.R

/**
 * Paints [R.color.safe_area] in the status and navigation bar insets, and white
 * in the content area, for every screen.
 */
@Composable
fun AppSafeArea(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!LocalInspectionMode.current) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.safe_area))
            .windowInsetsPadding(WindowInsets.systemBars)
            .background(colorResource(R.color.white))
    ) {
        content()
    }
}
