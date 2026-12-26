package com.mvldev.assignment.ui.cache

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mvldev.assignment.ui.navigation.AppRoute

fun NavGraphBuilder.cachedLocationsScreen(onLocationApplied: () -> Unit) {
    composable(
        route = AppRoute.SCREEN_5,
        arguments = listOf(
            navArgument(AppRoute.SLOT_ARG) { type = NavType.StringType }
        )
    ) {
        CachedLocationsScreen(onLocationApplied = onLocationApplied)
    }
}
