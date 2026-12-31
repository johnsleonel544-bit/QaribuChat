package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
    AMOLED("AMOLED")
}

enum class AccentPalette(
    val label: String,
    val lightPrimary: Color,
    val darkPrimary: Color,
    val lightContainer: Color,
    val darkContainer: Color
) {
    BURGUNDY(
        label = "Burgundy",
        lightPrimary = QaribuBurgundy,
        darkPrimary = QaribuDarkPrimary,
        lightContainer = QaribuBurgundySoft,
        darkContainer = QaribuDarkPrimaryContainer
    ),
    CORAL(
        label = "Coral",
        lightPrimary = AccentCoralLight,
        darkPrimary = AccentCoralDark,
        lightContainer = QaribuCoralSoft,
        darkContainer = Color(0xFF422120)
    ),
    PLUM(
        label = "Plum",
        lightPrimary = AccentPlumLight,
        darkPrimary = AccentPlumDark,
        lightContainer = Color(0xFFF1E6F3),
        darkContainer = Color(0xFF331B36)
    ),
    SAGE(
        label = "Sage",
        lightPrimary = AccentSageLight,
        darkPrimary = AccentSageDark,
        lightContainer = QaribuMintSoft,
        darkContainer = Color(0xFF14352C)
    )
}

@Immutable
data class QaribuExtendedColors(
    val isDark: Boolean,
    val isAmoled: Boolean,
    val elevatedSurface: Color,
    val subtleSurface: Color,
    val border: Color,
    val coral: Color,
    val coralSoft: Color,
    val mint: Color,
    val mintDeep: Color,
    val mintSoft: Color,
    val outgoingBubble: Color,
    val onOutgoingBubble: Color,
    val incomingBubble: Color,
    val onIncomingBubble: Color,
    val navBarSurface: Color
)

val LocalQaribuColors = staticCompositionLocalOf {
    QaribuExtendedColors(
        isDark = false,
        isAmoled = false,
        elevatedSurface = QaribuSurfaceWhite,
        subtleSurface = QaribuSurfaceSubtle,
        border = QaribuBorder,
        coral = QaribuCoral,
        coralSoft = QaribuCoralSoft,
        mint = QaribuMint,
        mintDeep = QaribuMintDeep,
        mintSoft = QaribuMintSoft,
        outgoingBubble = QaribuBurgundy,
        onOutgoingBubble = Color.White,
        incomingBubble = QaribuSurfaceWhite,
        onIncomingBubble = QaribuTextPrimary,
        navBarSurface = Color(0xF5FFFFFF)
    )
}

object QaribuThemeTokens {
    val colors: QaribuExtendedColors
        @Composable get() = LocalQaribuColors.current
}

@Composable
fun QaribuChatTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    accentPalette: AccentPalette = AccentPalette.BURGUNDY,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
    }
    val useAmoled = themeMode == ThemeMode.AMOLED

    val colorScheme = if (!useDark) {
        lightColorScheme(
            primary = accentPalette.lightPrimary,
            onPrimary = Color.White,
            primaryContainer = accentPalette.lightContainer,
            onPrimaryContainer = QaribuBurgundyDark,
            secondary = QaribuCoral,
            onSecondary = Color.White,
            secondaryContainer = QaribuCoralSoft,
            onSecondaryContainer = QaribuBurgundyDark,
            tertiary = QaribuMintDeep,
            onTertiary = Color.White,
            tertiaryContainer = QaribuMintSoft,
            onTertiaryContainer = QaribuMintDeep,
            background = QaribuCreamBackground,
            onBackground = QaribuTextPrimary,
            surface = QaribuSurfaceWhite,
            onSurface = QaribuTextPrimary,
            surfaceVariant = QaribuSurfaceSubtle,
            onSurfaceVariant = QaribuTextSecondary,
            outline = QaribuBorder,
            outlineVariant = QaribuBorder.copy(alpha = 0.65f)
        )
    } else {
        val bg = if (useAmoled) QaribuAmoledBackground else QaribuDarkBackground
        val surface = if (useAmoled) QaribuAmoledSurface else QaribuDarkSurface
        val elevated = if (useAmoled) QaribuAmoledElevated else QaribuDarkElevated
        val border = if (useAmoled) QaribuAmoledBorder else QaribuDarkBorder
        darkColorScheme(
            primary = accentPalette.darkPrimary,
            onPrimary = Color.White,
            primaryContainer = accentPalette.darkContainer,
            onPrimaryContainer = Color.White,
            secondary = QaribuCoral,
            onSecondary = QaribuDarkBackground,
            secondaryContainer = Color(0xFF3E2223),
            onSecondaryContainer = QaribuCoralSoft,
            tertiary = QaribuMint,
            onTertiary = QaribuDarkBackground,
            tertiaryContainer = Color(0xFF19352D),
            onTertiaryContainer = QaribuMint,
            background = bg,
            onBackground = QaribuDarkTextPrimary,
            surface = surface,
            onSurface = QaribuDarkTextPrimary,
            surfaceVariant = elevated,
            onSurfaceVariant = QaribuDarkTextSecondary,
            outline = border,
            outlineVariant = border.copy(alpha = 0.7f)
        )
    }

    val extendedColors = if (!useDark) {
        QaribuExtendedColors(
            isDark = false,
            isAmoled = false,
            elevatedSurface = QaribuSurfaceWhite,
            subtleSurface = QaribuSurfaceSubtle,
            border = QaribuBorder,
            coral = QaribuCoral,
            coralSoft = QaribuCoralSoft,
            mint = QaribuMint,
            mintDeep = QaribuMintDeep,
            mintSoft = QaribuMintSoft,
            outgoingBubble = accentPalette.lightPrimary,
            onOutgoingBubble = Color.White,
            incomingBubble = QaribuSurfaceWhite,
            onIncomingBubble = QaribuTextPrimary,
            navBarSurface = Color(0xFAFFFFFF)
        )
    } else {
        val elevated = if (useAmoled) QaribuAmoledElevated else QaribuDarkElevated
        val border = if (useAmoled) QaribuAmoledBorder else QaribuDarkBorder
        QaribuExtendedColors(
            isDark = true,
            isAmoled = useAmoled,
            elevatedSurface = elevated,
            subtleSurface = if (useAmoled) Color(0xFF101015) else Color(0xFF1B1C24),
            border = border,
            coral = QaribuCoral,
            coralSoft = Color(0xFF3E2223),
            mint = QaribuMint,
            mintDeep = QaribuMint,
            mintSoft = Color(0xFF19352D),
            outgoingBubble = accentPalette.darkPrimary,
            onOutgoingBubble = Color.White,
            incomingBubble = elevated,
            onIncomingBubble = QaribuDarkTextPrimary,
            navBarSurface = if (useAmoled) Color(0xFA0E0E13) else Color(0xFA181921)
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !useDark
            insetsController.isAppearanceLightNavigationBars = !useDark
        }
    }

    CompositionLocalProvider(LocalQaribuColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = QaribuTypography,
            shapes = QaribuShapes,
            content = content
        )
    }
}
