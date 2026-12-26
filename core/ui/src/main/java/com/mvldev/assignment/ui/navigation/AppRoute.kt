package com.mvldev.assignment.ui.navigation

import com.mvldev.assignment.domain.model.LocationSlot

/** Compose Navigation route constants shared by the graph and screens. */
object AppRoute {
    const val MAP = "map"
    const val SLOT_ARG = "slot"
    const val DETAIL = "detail/{$SLOT_ARG}"
    const val SCREEN_3 = "screen3"
    const val SCREEN_4 = "screen4"
    const val SCREEN_5 = "screen5/{$SLOT_ARG}"

    /** @param slot A or B; encoded as lowercase path segment */
    fun detail(slot: LocationSlot): String = "detail/${slot.name.lowercase()}"

    /** Screen 5 picker for an unset A or B slot. */
    fun screen5(slot: LocationSlot): String = "screen5/${slot.name.lowercase()}"
}

/** Parses the `detail/{slot}` argument. Unknown values default to A. */
fun parseLocationSlot(raw: String?): LocationSlot =
    runCatching { LocationSlot.valueOf(raw.orEmpty().uppercase()) }.getOrDefault(LocationSlot.A)
