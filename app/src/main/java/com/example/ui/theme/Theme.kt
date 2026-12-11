package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Shapes
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealLight,
    onPrimaryContainer = TealDark,
    secondary = EmergencyRed,
    onSecondary = Color.White,
    secondaryContainer = EmergencyRedLight,
    onSecondaryContainer = EmergencyRedDark,
    tertiary = ModernBlue,
    onTertiary = Color.White,
    tertiaryContainer = ModernBlueLight,
    onTertiaryContainer = ModernBlueDark,
    background = AppCanvasLight,
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = Slate200,
    outlineVariant = Slate300,
    error = EmergencyRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF003830),
    primaryContainer = Color(0xFF134E48),
    onPrimaryContainer = Color(0xFF99F6E4),
    secondary = Color(0xFFFB7185),
    onSecondary = Color(0xFF4C0519),
    tertiary = Color(0xFF60A5FA),
    onTertiary = Color(0xFF1E3A8A),
    background = Color(0xFF0B1120),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF1E293B),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Color(0xFFE2E8F0),
    outline = Color(0xFF475569)
)

val HelpBridgeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun modernTopBarColors(): TopAppBarColors = TopAppBarDefaults.topAppBarColors(
    containerColor = Color.White,
    scrolledContainerColor = Color.White,
    navigationIconContentColor = Slate900,
    titleContentColor = Slate900,
    actionIconContentColor = Slate700
)

@Composable
fun modernFilterChipColors(
    accentColor: Color = TealPrimary,
    accentContainer: Color = TealContainer,
    accentDark: Color = TealDark
): SelectableChipColors = FilterChipDefaults.filterChipColors(
    containerColor = Color.White,
    labelColor = Slate700,
    iconColor = Slate600,
    selectedContainerColor = accentContainer,
    selectedLabelColor = accentDark,
    selectedLeadingIconColor = accentColor
)

@Composable
fun modernOutlinedTextFieldColors(
    accentColor: Color = TealPrimary
): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accentColor,
    unfocusedBorderColor = Slate300,
    focusedLabelColor = accentColor,
    unfocusedLabelColor = Slate600,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    cursorColor = accentColor
)

@Composable
fun HelpBridgeTheme(
    darkTheme: Boolean = false, // Lock cohesive modern light civic-tech theme across all screens
    dynamicColor: Boolean = false,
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = HelpBridgeTypography,
        shapes = HelpBridgeShapes,
        content = content
    )
}
