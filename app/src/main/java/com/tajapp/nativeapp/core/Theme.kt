package com.tajapp.nativeapp.core

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class TajColors(
    val name: String,
    val bg: Color,
    val accent: Color,
    val accentText: Color,
    val onAccent: Color,
    val text: Color,
    val sub: Color,
    val card: Color,
    val border: Color,
    val accentSoft: Color,
    val nav: Color,
    val dark: Boolean
)

object TajPalettes {
    private val glass = Color(0x0FFFFFFF)
    private val glassBorder = Color(0x1AFFFFFF)

    val all: List<TajColors> = listOf(
        TajColors("Ocean Luxury", Color(0xFF071629), Color(0xFF19D6C5), Color(0xFF19D6C5), Color(0xFF04201D), Color.White, Color(0xFF9DB6C7), glass, glassBorder, Color(0x2919D6C5), Color(0xFF05101F), true),
        TajColors("Midnight Blue", Color(0xFF10131C), Color(0xFF5688FF), Color(0xFF7AA2FF), Color(0xFF0A1020), Color.White, Color(0xFFA3ACC0), glass, glassBorder, Color(0x2E5688FF), Color(0xFF0B0D14), true),
        TajColors("Emerald", Color(0xFF10251D), Color(0xFF45D69A), Color(0xFF45D69A), Color(0xFF07261A), Color.White, Color(0xFFA2BFB2), glass, glassBorder, Color(0x2945D69A), Color(0xFF0B1B15), true),
        TajColors("Royal Purple", Color(0xFF21142F), Color(0xFFB68AFF), Color(0xFFB68AFF), Color(0xFF1D0F2E), Color.White, Color(0xFFB9A9CC), glass, glassBorder, Color(0x2EB68AFF), Color(0xFF190F25), true),
        TajColors("Black Gold", Color(0xFF171717), Color(0xFFD5AD62), Color(0xFFD5AD62), Color(0xFF1B1405), Color.White, Color(0xFFB3AB9A), glass, glassBorder, Color(0x29D5AD62), Color(0xFF101010), true),
        TajColors("Arctic Light", Color(0xFFF1F5FA), Color(0xFF2478E5), Color(0xFF1A5FC0), Color.White, Color(0xFF0F1C2E), Color(0xFF4B5D73), Color.White, Color(0x1A0F1C2E), Color(0x1F2478E5), Color.White, false)
    )

    /** Palette to show: the chosen one, or Ocean/Arctic when the user follows the system theme. */
    fun resolve(index: Int, followSystem: Boolean, systemDark: Boolean): TajColors =
        if (followSystem) (if (systemDark) all[0] else all[5]) else all[index.coerceIn(0, all.lastIndex)]
}

val LocalTaj = staticCompositionLocalOf { TajPalettes.all[0] }

@Composable
fun TajTheme(colors: TajColors, content: @Composable () -> Unit) {
    val scheme = if (colors.dark) {
        darkColorScheme(
            primary = colors.accent, onPrimary = colors.onAccent,
            background = colors.bg, surface = colors.bg,
            onBackground = colors.text, onSurface = colors.text,
            outline = colors.border
        )
    } else {
        lightColorScheme(
            primary = colors.accent, onPrimary = colors.onAccent,
            background = colors.bg, surface = colors.bg,
            onBackground = colors.text, onSurface = colors.text,
            outline = colors.border
        )
    }
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalTaj provides colors, content = content)
    }
}
