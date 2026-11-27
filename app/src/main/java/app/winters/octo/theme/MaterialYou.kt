package app.winters.octo.theme

import android.content.Context
import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.toArgb

// Material You: the app takes Android's wallpaper colors, goes light or
// dark with the phone, and uses Android's own navigation bar. Android 12
// and later make the wallpaper colors; earlier phones keep Octo's themes.

// Whether this phone makes wallpaper colors.
val materialYouSupported: Boolean
    @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

// Material You's light or dark, as Android's own apps offer it.
enum class MaterialYouMode(val label: String) {
    System("System default"),
    Light("Light"),
    Dark("Dark");

    fun dark(deviceDark: Boolean): Boolean = when (this) {
        System -> deviceDark
        Light -> false
        Dark -> true
    }

    companion object {
        fun named(name: String?): MaterialYouMode = entries.firstOrNull { it.name == name } ?: System
    }
}

// Whether Material You is on and drawing, for the parts that change with it.
val LocalMaterialYou = staticCompositionLocalOf { false }

// The wallpaper's color scheme, dark or light. Null before Android 12.
fun wallpaperScheme(context: Context, dark: Boolean): ColorScheme? =
    if (materialYouSupported) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        null
    }

// The theme Octo draws over the wallpaper's colors: Octo's own dark theme or
// Daylight, which say how the palette treats a dark or a light page.
fun materialYouTheme(dark: Boolean): ThemeChoice = if (dark) ThemeChoice.Octo else ThemeChoice.Daylight

// A wallpaper scheme as a theme's own colors: Material's surface steps for
// the page, cards, raised rows and sheets, its words for Octo's words, and
// its primary, tertiary and secondary as the accent, complement and third.
// The glow behind the pages comes from the containers. Opacities follow
// Octo's dark and light themes.
fun ColorScheme.toThemeBase(dark: Boolean): ThemeBase = ThemeBase(
    page = surface.toArgb(),
    card = surfaceContainer.toArgb(),
    raised = surfaceContainerHigh.toArgb(),
    sheet = surfaceContainerHigh.toArgb(),
    sheetAlpha = 1000,
    edge = outlineVariant.toArgb(),
    text = onSurface.toArgb(),
    secondary = onSurfaceVariant.toArgb(),
    muted = outline.toArgb(),
    accent = primary.toArgb(),
    complement = tertiary.toArgb(),
    third = secondary.toArgb(),
    glow = listOf(primaryContainer.toArgb(), tertiaryContainer.toArgb(), secondaryContainer.toArgb()),
    ink = onSurface.toArgb(),
    inkSecondary = if (dark) 560 else 610,
    inkTertiary = 250,
    offTrack = if (dark) 380 else 470,
    shadow = if (dark) 1000 else 250,
)
