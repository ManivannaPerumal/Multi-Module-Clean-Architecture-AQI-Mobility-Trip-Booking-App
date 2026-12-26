package com.mvldev.assignment.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mvldev.assignment.core.ui.R

val Pretendard = FontFamily(
    Font(R.font.pretendard_regular, FontWeight.Normal),
    Font(R.font.pretendard_medium, FontWeight.Medium),
    Font(R.font.pretendard_semibold, FontWeight.SemiBold),
    Font(R.font.pretendard_bold, FontWeight.Bold)
)

/** Custom Figma text tokens that do not map to Material 3 roles. */
object AppTextStyles {
    /** Pretendard Bold 20sp / 24sp. AQI badge and other title-weight copy. */
    val titleBold = TextStyle(
        fontFamily = Pretendard,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    )

    /** Pretendard Bold 20sp / 28sp. A/B slot labels, button text, and similar. */
    val labelBold = TextStyle(
        fontFamily = Pretendard,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    )

    /** Pretendard Bold 24sp / 32sp. Location slot letter and address/title. */
    val headingBold = TextStyle(
        fontFamily = Pretendard,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    )

    /** Pretendard Bold 18sp / 24sp. AQI, nickname, and other label/value rows. */
    val metaBold = TextStyle(
        fontFamily = Pretendard,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    )
}

private val defaultTypography = Typography()

/** Material 3 typography used by [AndroidAppTheme]. */
val Typography = Typography(
    displayLarge = defaultTypography.displayLarge.copy(fontFamily = Pretendard),
    displayMedium = defaultTypography.displayMedium.copy(fontFamily = Pretendard),
    displaySmall = defaultTypography.displaySmall.copy(fontFamily = Pretendard),
    headlineLarge = defaultTypography.headlineLarge.copy(fontFamily = Pretendard),
    headlineMedium = defaultTypography.headlineMedium.copy(fontFamily = Pretendard),
    headlineSmall = defaultTypography.headlineSmall.copy(fontFamily = Pretendard),
    titleLarge = defaultTypography.titleLarge.copy(fontFamily = Pretendard),
    titleMedium = defaultTypography.titleMedium.copy(fontFamily = Pretendard),
    titleSmall = defaultTypography.titleSmall.copy(fontFamily = Pretendard),
    bodyLarge = defaultTypography.bodyLarge.copy(fontFamily = Pretendard),
    bodyMedium = defaultTypography.bodyMedium.copy(fontFamily = Pretendard),
    bodySmall = defaultTypography.bodySmall.copy(fontFamily = Pretendard),
    labelLarge = defaultTypography.labelLarge.copy(fontFamily = Pretendard),
    labelMedium = defaultTypography.labelMedium.copy(fontFamily = Pretendard),
    labelSmall = defaultTypography.labelSmall.copy(fontFamily = Pretendard)
)
