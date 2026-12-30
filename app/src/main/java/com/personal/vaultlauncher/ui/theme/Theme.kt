package com.personal.vaultlauncher.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.personal.vaultlauncher.data.ThemeMode

// iPhone 15 Pro Titanium / OLED Dark Palette
val VaultBackground = Color(0xFF07090D)
val VaultSurface = Color(0xCC1C2029)
val VaultSurfaceElevated = Color(0xFF252A36)
val VaultDockGlass = Color(0x66242936)
val VaultBorder = Color(0x24FFFFFF)

val TitaniumBlue = Color(0xFF3B82F6)
val TitaniumGlowTop = Color(0xFF1E3A5F)
val TitaniumGlowMid = Color(0xFF162033)

val EmeraldAccent = Color(0xFF10B981)
val EmeraldSurface = Color(0xCC07281F)
val EmeraldBorder = Color(0x4410B981)

val IndigoAccent = Color(0xFF60A5FA)

val TextPrimary = Color(0xFFF9FAFB)
val TextSecondary = Color(0xFFD1D5DB)
val TextMuted = Color(0xFF9CA3AF)

private val VaultDarkColorScheme = darkColorScheme(
    primary = EmeraldAccent,
    onPrimary = Color(0xFF032217),
    primaryContainer = EmeraldSurface,
    onPrimaryContainer = Color(0xFF6EE7B7),
    secondary = TitaniumBlue,
    onSecondary = Color.White,
    background = VaultBackground,
    onBackground = TextPrimary,
    surface = VaultSurface,
    onSurface = TextPrimary,
    surfaceVariant = VaultSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = VaultBorder
)

private val VaultTypography = Typography(
    displayLarge = TextStyle(
        fontSize = 58.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-2.0).sp,
        color = TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.4).sp,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        color = TextPrimary
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        color = TextSecondary
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = TextSecondary
    )
)

@Composable
fun VaultLauncherTheme(
    themeMode: ThemeMode = ThemeMode.WALLPAPER,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        themeMode == ThemeMode.MATERIAL_YOU && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            dynamicDarkColorScheme(context)
        }
        themeMode == ThemeMode.OLED_BLACK -> {
            VaultDarkColorScheme.copy(
                background = Color.Black,
                surface = Color(0xFF111318)
            )
        }
        else -> VaultDarkColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VaultTypography,
        content = content
    )
}
