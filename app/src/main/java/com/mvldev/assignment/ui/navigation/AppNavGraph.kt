package com.mvldev.assignment.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.mvldev.assignment.ui.booking.bookingScreen
import com.mvldev.assignment.ui.cache.cachedLocationsScreen
import com.mvldev.assignment.ui.detail.detailScreen
import com.mvldev.assignment.ui.history.historyScreen
import com.mvldev.assignment.ui.map.mapScreen

/**
 * Root Compose navigation graph hosted by [com.mvldev.assignment.MainActivity].
 * Each destination owns its own Hilt ViewModel.
 */
@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val resetToFreshMap: () -> Unit = {
        navController.navigate(AppRoute.MAP) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoute.MAP
    ) {
        mapScreen(
            onOpenSlot = { slot ->
                navController.navigate(AppRoute.detail(slot))
            },
            onPickCached = { slot ->
                navController.navigate(AppRoute.screen5(slot))
            },
            onBook = {
                navController.navigate(AppRoute.SCREEN_3) {
                    launchSingleTop = true
                }
            }
        )
        detailScreen(
            onBack = { navController.popBackStack() }
        )
        bookingScreen(
            onConfirm = { navController.navigate(AppRoute.SCREEN_4) },
            onBackToMap = resetToFreshMap
        )
        historyScreen(
            onBookingSelected = {
                navController.popBackStack(AppRoute.MAP, inclusive = false)
            },
            onBackToMap = resetToFreshMap
        )
        cachedLocationsScreen(
            onLocationApplied = { navController.popBackStack() }
        )
    }
}
