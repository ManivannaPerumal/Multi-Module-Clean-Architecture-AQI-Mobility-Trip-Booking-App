package com.mvldev.assignment.ui.common

import java.util.Locale
import kotlin.math.round

/**
 * At most two digits after the decimal. Whole rupee amounts render as `100`
 * not `100.00`; `200.567` renders as `200.57`.
 */
fun formatPrice(price: Double): String {
    val rounded = round(price * 100.0) / 100.0
    val asLong = rounded.toLong()
    return if (rounded == asLong.toDouble()) {
        asLong.toString()
    } else {
        String.format(Locale.US, "%.2f", rounded)
            .trimEnd('0')
            .trimEnd('.')
    }
}
