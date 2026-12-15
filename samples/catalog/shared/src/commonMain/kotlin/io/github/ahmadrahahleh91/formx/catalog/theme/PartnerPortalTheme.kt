package io.github.ahmadrahahleh91.formx.catalog.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val partnerColorScheme =
    lightColorScheme(
        primary = Color(0xFF006C4C),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF9DF4C9),
        onPrimaryContainer = Color(0xFF002114),
        secondary = Color(0xFF4D5F7A),
        secondaryContainer = Color(0xFFD5E3FF),
        surface = Color(0xFFFFFBFF),
        surfaceVariant = Color(0xFFE0E4DA),
        error = Color(0xFFB3261E),
    )

private val partnerTypography =
    Typography(
        headlineMedium =
            TextStyle(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 30.sp,
            ),
        titleLarge =
            TextStyle(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
            ),
        bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp),
        labelLarge =
            TextStyle(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            ),
    )

/** A stand-in for an application's own brand theme; FormX Compose reads it without adapters. */
@Composable
internal fun PartnerPortalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = partnerColorScheme,
        typography = partnerTypography,
        content = content,
    )
}
