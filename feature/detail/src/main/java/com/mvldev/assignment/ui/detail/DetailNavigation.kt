package com.mvldev.assignment.ui.detail

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mvldev.assignment.ui.navigation.AppRoute

fun NavGraphBuilder.detailScreen(onBack: () -> Unit) {
    composable(
        route = AppRoute.DETAIL,
        arguments = listOf(
            navArgument(AppRoute.SLOT_ARG) { type = NavType.StringType }
        )
    ) {
        LocationDetailScreen(onBack = onBack)
    }
}
