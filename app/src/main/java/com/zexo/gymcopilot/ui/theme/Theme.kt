package com.zexo.gymcopilot.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryTurquoise,
    secondary = SecondaryGray,
    tertiary = PrimaryTurquoise,
    background = DarkBackground,
    surface = SurfaceColor,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    error = ErrorRed
)

val GymBackgroundGradient = Brush.verticalGradient(
    0.0f to DarkBackgroundTop,
    0.25f to DarkBackground,
    1.0f to DarkBackground
)

val LocalButtonBackgroundColor = compositionLocalOf { Color(0xFF00222E) }
val LocalBottomNavBackgroundColor = compositionLocalOf { Color(0xFF00151C) }
val LocalAppTextColor = compositionLocalOf { Color.White }

fun getButtonStyleShape(style: Int): Shape {
    return when (style) {
        0 -> RoundedCornerShape(0.dp) // Recto
        1 -> RoundedCornerShape(14.dp) // Redondeado (actual)
        2 -> RoundedCornerShape(24.dp) // Más redondeado
        3 -> CircleShape // Totalmente redondeado
        else -> RoundedCornerShape(14.dp)
    }
}

@Composable
fun GymCopilotTheme(
    textColor: Color = LocalAppTextColor.current,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = PrimaryTurquoise,
        secondary = SecondaryGray,
        tertiary = PrimaryTurquoise,
        background = DarkBackground,
        surface = SurfaceColor,
        onPrimary = Color.Black,
        onSecondary = textColor,
        onTertiary = Color.Black,
        onBackground = textColor,
        onSurface = textColor,
        error = ErrorRed
    )
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = DarkBackgroundTop.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    CompositionLocalProvider(
        LocalContentColor provides textColor
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
