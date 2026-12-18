package com.example.sports.ui.theme

import android.app.Activity
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.sports.model.AccentPreset

@Composable
fun SportsTheme(
    darkTheme: Boolean = true,
    accentPreset: AccentPreset = AccentPreset.NeonLime,
    content: @Composable () -> Unit
) {
    val onPrimaryColor = if (accentPreset == AccentPreset.CrimsonPulse) Color.White else Color(0xFF090D12)
    val onSecondaryColor = if (accentPreset == AccentPreset.CyberCyan) Color.White else Color(0xFF090D12)

    val lightPrimary = when (accentPreset) {
        AccentPreset.NeonLime -> Color(0xFF56A800)
        AccentPreset.CyberCyan -> Color(0xFF008FB3)
        AccentPreset.ElectricOrange -> Color(0xFFE65100)
        AccentPreset.CrimsonPulse -> Color(0xFFD50032)
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accentPreset.primary,
            onPrimary = onPrimaryColor,
            primaryContainer = accentPreset.primary.copy(alpha = 0.16f),
            onPrimaryContainer = accentPreset.primary,
            secondary = accentPreset.secondary,
            onSecondary = onSecondaryColor,
            secondaryContainer = accentPreset.secondary.copy(alpha = 0.16f),
            onSecondaryContainer = accentPreset.secondary,
            tertiary = LiveRed,
            onTertiary = Color.White,
            background = DarkBackground,
            onBackground = DarkOnSurface,
            surface = DarkSurface,
            onSurface = DarkOnSurface,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkOnSurfaceVariant,
            outline = DarkOutline,
            outlineVariant = Color(0xFF1D2636),
            error = LiveRed,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = lightPrimary,
            onPrimary = Color.White,
            primaryContainer = lightPrimary.copy(alpha = 0.14f),
            onPrimaryContainer = lightPrimary,
            secondary = accentPreset.secondary,
            onSecondary = Color(0xFF090D12),
            secondaryContainer = accentPreset.secondary.copy(alpha = 0.16f),
            onSecondaryContainer = Color(0xFF0F172A),
            tertiary = LiveRed,
            onTertiary = Color.White,
            background = LightBackground,
            onBackground = LightOnSurface,
            surface = LightSurface,
            onSurface = LightOnSurface,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightOnSurfaceVariant,
            outline = LightOutline,
            outlineVariant = Color(0xFFE2E8F0),
            error = LiveRed,
            onError = Color.White
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography
    ) {
        CompositionLocalProvider(LocalContentColor provides colorScheme.onBackground) {
            content()
        }
    }
}
