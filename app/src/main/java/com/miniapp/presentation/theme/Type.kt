package com.miniapp.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.miniapp.R

val AppFontFamily = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold)
)

private fun appTextStyle(
    size: TextUnit,
    lineHeight: TextUnit,
    weight: FontWeight = FontWeight.Normal
) = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight,
    letterSpacing = 0.sp
)

val AppTypography = Typography(

    headlineSmall = appTextStyle(
        24.sp, 32.sp, FontWeight.Bold
    ),

    titleLarge = appTextStyle(
        22.sp, 28.sp, FontWeight.SemiBold
    ),

    titleMedium = appTextStyle(
        16.sp, 24.sp, FontWeight.SemiBold
    ),

    titleSmall = appTextStyle(
        14.sp, 20.sp, FontWeight.SemiBold
    ),

    bodyLarge = appTextStyle(
        16.sp, 24.sp
    ),

    bodyMedium = appTextStyle(
        14.sp, 20.sp
    ),

    labelLarge = appTextStyle(
        14.sp, 20.sp, FontWeight.Medium
    ),

    labelMedium = appTextStyle(
        12.sp, 16.sp, FontWeight.Medium
    ),

    labelSmall = appTextStyle(
        11.sp, 16.sp, FontWeight.Medium
    )
)
