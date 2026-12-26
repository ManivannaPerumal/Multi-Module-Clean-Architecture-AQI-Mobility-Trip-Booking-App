package com.mvldev.assignment.ui.booking

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mvldev.assignment.ui.navigation.AppRoute

fun NavGraphBuilder.bookingScreen(
    onConfirm: () -> Unit,
    onBackToMap: () -> Unit,
) {
    composable(route = AppRoute.SCREEN_3) {
        BookingScreen(
            onConfirm = onConfirm,
            onBackToMap = onBackToMap
        )
    }
}
