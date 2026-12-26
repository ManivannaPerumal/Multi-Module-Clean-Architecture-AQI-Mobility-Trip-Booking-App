package com.mvldev.assignment.domain.model

/**
 * List-index slot letter: A–Z, then A1, B1, … Z1, A2, …
 */
fun sequentialSlotLabel(index: Int): String {
    val letter = 'A' + (index % 26)
    val cycle = index / 26
    return if (cycle == 0) letter.toString() else "$letter$cycle"
}
