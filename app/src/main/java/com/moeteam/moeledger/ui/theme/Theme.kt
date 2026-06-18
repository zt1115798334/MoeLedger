package com.moeteam.moeledger.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ==========================================
// 颜色定义
// ==========================================

val Pink40 = Color(0xFFFF85A2)
val Pink80 = Color(0xFFFFB7C5)
val PinkGrey40 = Color(0xFF6A5E65)
val PinkGrey80 = Color(0xFFD0C8CE)
val Teal40 = Color(0xFF8BC7A3)
val Teal80 = Color(0xFFA8DFBF)

// ==========================================
// Light Color Scheme
// ==========================================

private val LightColorScheme = lightColorScheme(
    primary = Pink40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE4EB),
    onPrimaryContainer = Color(0xFF5C1A2A),
    
    secondary = Pink80,
    onSecondary = Color(0xFF5C1A2A),
    secondaryContainer = Color(0xFFFFF0F3),
    onSecondaryContainer = Color(0xFF5C1A2A),
    
    tertiary = Teal40,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE8F5EE),
    onTertiaryContainer = Color(0xFF1A3D2A),
    
    background = Color(0xFFFFFBFE),
    onBackground = Color(0xFF2E2430),
    
    surface = Color(0xFFFFFBFE),
    onSurface = Color(0xFF2E2430),
    surfaceVariant = Color(0xFFF8F4F6),
    onSurfaceVariant = Color(0xFF6A5E65),
    
    outline = Color(0xFFD0C8CE),
    outlineVariant = Color(0xFFF0EBEE),
    
    error = Color(0xFFFF9B9B),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFFFFE8E8),
    onErrorContainer = Color(0xFF5C1A1A)
)

// ==========================================
// Dark Color Scheme
// ==========================================

private val DarkColorScheme = darkColorScheme(
    primary = Pink80,
    onPrimary = Color(0xFF5C1A2A),
    primaryContainer = Color(0xFF8A3A52),
    onPrimaryContainer = Color(0xFFFFE4EB),
    
    secondary = PinkGrey80,
    onSecondary = Color(0xFF5C1A2A),
    secondaryContainer = Color(0xFF8A5A6A),
    onSecondaryContainer = Color(0xFFFFF0F3),
    
    tertiary = Teal80,
    onTertiary = Color(0xFF1A3D2A),
    tertiaryContainer = Color(0xFF3D6A50),
    onTertiaryContainer = Color(0xFFE8F5EE),
    
    background = Color(0xFF1A1218),
    onBackground = Color(0xFFF8F4F6),
    
    surface = Color(0xFF1A1218),
    onSurface = Color(0xFFF8F4F6),
    surfaceVariant = Color(0xFF2E2430),
    onSurfaceVariant = Color(0xFFD0C8CE),
    
    outline = Color(0xFF6A5E65),
    outlineVariant = Color(0xFF4A3E45),
    
    error = Color(0xFFFFB8B8),
    onError = Color(0xFF5C1A1A),
    errorContainer = Color(0xFF8A3A3A),
    onErrorContainer = Color(0xFFFFE8E8)
)

// ==========================================
// Theme Function
// ==========================================

@Composable
fun MoeLedgerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MoeTypography,
        shapes = MoeShapes,
        content = content
    )
}
