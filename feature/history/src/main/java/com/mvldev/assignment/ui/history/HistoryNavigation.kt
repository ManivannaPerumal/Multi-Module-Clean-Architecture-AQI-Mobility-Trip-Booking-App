package com.mvldev.assignment.ui.history

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mvldev.assignment.ui.navigation.AppRoute

fun NavGraphBuilder.historyScreen(
    onBookingSelected: () -> Unit,
    onBackToMap: () -> Unit,
) {
    composable(route = AppRoute.SCREEN_4) {
        HistoryScreen(
            onBookingSelected = onBookingSelected,
            onBackToMap = onBackToMap
        )
    }
}
