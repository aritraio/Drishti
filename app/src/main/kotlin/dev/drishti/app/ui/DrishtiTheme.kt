package dev.drishti.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object DrishtiColors {
    val TealPrimary = Color(0xFF0B4F6C)
    val TealPrimaryDark = Color(0xFF7CD0F5)
    val StopCrimson = Color(0xFFB3261E)
    val StopCrimsonDark = Color(0xFFF2B8B5)
    val WarningAmber = Color(0xFF9A5B00)
    val WarningAmberBg = Color(0xFFFFF4E0)
    val WarningAmberBgDark = Color(0xFF3A2800)
    val FocusOutlineLight = Color(0xFFD97706)
    val FocusOutlineDark = Color(0xFFFBBF24)
    val ReadyGreen = Color(0xFF14532D)
    val ReadyGreenBg = Color(0xFFE7F6EC)
    val ReadyGreenBgDark = Color(0xFF12301D)
}

private val LightColors = lightColorScheme(
    primary = DrishtiColors.TealPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EEF8),
    onPrimaryContainer = Color(0xFF062C3D),
    secondary = Color(0xFF2B4C59),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE4ECEF),
    onSecondaryContainer = Color(0xFF142830),
    error = DrishtiColors.StopCrimson,
    onError = Color.White,
    background = Color(0xFFF8FAFB),
    onBackground = Color(0xFF10181C),
    surface = Color.White,
    onSurface = Color(0xFF10181C),
    outline = Color(0xFF4F5D64),
)

private val DarkColors = darkColorScheme(
    primary = DrishtiColors.TealPrimaryDark,
    onPrimary = Color(0xFF002B3D),
    primaryContainer = Color(0xFF0A435C),
    onPrimaryContainer = Color(0xFFE1F5FE),
    secondary = Color(0xFFB0CAD6),
    onSecondary = Color(0xFF162C36),
    secondaryContainer = Color(0xFF233740),
    onSecondaryContainer = Color(0xFFE3EEF2),
    error = DrishtiColors.StopCrimsonDark,
    onError = Color(0xFF5A0A05),
    background = Color(0xFF0D1316),
    onBackground = Color(0xFFF1F5F7),
    surface = Color(0xFF151E22),
    onSurface = Color(0xFFF1F5F7),
    outline = Color(0xFF93A5AE),
)

private val DrishtiTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 30.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold,
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
    ),
    titleMedium = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.Normal,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
    ),
    labelLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
    ),
)

@Composable
fun DrishtiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = DrishtiTypography,
        content = content,
    )
}
