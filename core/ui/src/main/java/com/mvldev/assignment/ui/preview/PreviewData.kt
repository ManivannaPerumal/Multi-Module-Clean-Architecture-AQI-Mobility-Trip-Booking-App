package com.mvldev.assignment.ui.preview

import androidx.compose.runtime.Composable
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.BookedLocation
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.ui.theme.AndroidAppTheme

/** Sample A point for Compose previews. */
val PreviewLocationA = SavedLocation(
    point = GeoPoint(1.3, 103.8),
    address = "Orchard Road",
    airQuality = AirQuality(value = 42),
    nickname = "home"
)

/** Sample B point for Compose previews. */
val PreviewLocationB = SavedLocation(
    point = GeoPoint(1.28, 103.85),
    address = "Marina Bay",
    airQuality = AirQuality(value = 55)
)

/** Sample booking for Compose previews. */
val PreviewBooking = Booking(
    pointA = BookedLocation(1.3, 103.8, 42, "Orchard Road", "home"),
    pointB = BookedLocation(1.28, 103.85, 55, "Marina Bay", null),
    price = 200.0,
    id = "preview-booking"
)

/** Light theme without dynamic color, safe for Studio previews. */
@Composable
fun PreviewTheme(content: @Composable () -> Unit) {
    AndroidAppTheme(dynamicColor = false, content = content)
}
