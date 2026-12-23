package com.floriancode.dartscounter.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Composable
fun DartsTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val darkTheme = isSystemInDarkTheme()
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && darkTheme -> dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> dynamicLightColorScheme(context)
        darkTheme -> darkColorScheme(
            primary = Color(0xFFB0C6FF),
            onPrimary = Color(0xFF102F60),
            primaryContainer = Color(0xFF2B4678),
            onPrimaryContainer = Color(0xFFD8E2FF),
            secondaryContainer = Color(0xFF3D4351),
            onSecondaryContainer = Color(0xFFDCE2F9),
            background = Color(0xFF111318),
            surface = Color(0xFF111318),
            surfaceVariant = Color(0xFF43474E),
            onSurfaceVariant = Color(0xFFC3C6D0)
        )
        else -> lightColorScheme(
            primary = Color(0xFF405E8F),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFD8E2FF),
            onPrimaryContainer = Color(0xFF001A41),
            secondaryContainer = Color(0xFFDCE2F9),
            onSecondaryContainer = Color(0xFF161C2C),
            background = Color(0xFFF9F9FF),
            surface = Color(0xFFF9F9FF),
            surfaceVariant = Color(0xFFDFE2EC),
            onSurfaceVariant = Color(0xFF43474E)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}
