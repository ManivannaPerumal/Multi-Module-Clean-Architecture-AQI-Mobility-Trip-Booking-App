package com.mvldev.assignment.ui.map

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.ui.navigation.AppRoute

fun NavGraphBuilder.mapScreen(
    onOpenSlot: (LocationSlot) -> Unit,
    onPickCached: (LocationSlot) -> Unit,
    onBook: () -> Unit,
) {
    composable(route = AppRoute.MAP) {
        MapScreen(
            onOpenSlot = onOpenSlot,
            onPickCached = onPickCached,
            onBook = onBook
        )
    }
}
