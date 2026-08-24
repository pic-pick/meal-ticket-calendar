package com.hwani.mealtickettracker.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = TicketBlue,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = TicketBlueContainer,
    secondary = TicketTeal,
    secondaryContainer = TicketTealContainer,
    background = TicketBackground,
    surface = TicketBackground,
    surfaceVariant = TicketSurfaceVariant,
)

private val DarkColorScheme = darkColorScheme(
    primary = TicketBlueDark,
    primaryContainer = TicketBlueDarkContainer,
    secondary = TicketTealDark,
    secondaryContainer = TicketTealDarkContainer,
    background = TicketBackgroundDark,
    surface = TicketBackgroundDark,
    surfaceVariant = TicketSurfaceVariantDark,
)

@Composable
fun MealTicketTheme(
    useDynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkTheme = isSystemInDarkTheme()
    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content,
    )
}

