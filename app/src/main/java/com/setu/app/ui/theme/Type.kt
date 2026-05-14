package com.setu.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val sans = FontFamily.SansSerif

internal val SetuTypography = Typography(
    displayLarge  = TextStyle(fontFamily = sans, fontWeight = FontWeight.Black,   fontSize = 64.sp, lineHeight = 68.sp),
    displayMedium = TextStyle(fontFamily = sans, fontWeight = FontWeight.ExtraBold, fontSize = 44.sp, lineHeight = 50.sp),
    displaySmall  = TextStyle(fontFamily = sans, fontWeight = FontWeight.Bold,    fontSize = 32.sp, lineHeight = 38.sp),

    headlineLarge  = TextStyle(fontFamily = sans, fontWeight = FontWeight.Bold,     fontSize = 28.sp, lineHeight = 34.sp),
    headlineMedium = TextStyle(fontFamily = sans, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp),
    headlineSmall  = TextStyle(fontFamily = sans, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),

    titleLarge  = TextStyle(fontFamily = sans, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = sans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = 0.15.sp),
    titleSmall  = TextStyle(fontFamily = sans, fontWeight = FontWeight.Medium,   fontSize = 14.sp, lineHeight = 20.sp),

    bodyLarge   = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium  = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall   = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),

    labelLarge  = TextStyle(fontFamily = sans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontFamily = sans, fontWeight = FontWeight.Medium,   fontSize = 13.sp, lineHeight = 16.sp),
    labelSmall  = TextStyle(fontFamily = sans, fontWeight = FontWeight.Medium,   fontSize = 11.sp, lineHeight = 16.sp),
)
