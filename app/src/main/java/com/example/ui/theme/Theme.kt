package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class BrandThemePreset(
    val id: String,
    val label: String,
    val subtitle: String,
    val primaryLight: Color,
    val secondaryLight: Color,
    val primaryDark: Color,
    val secondaryDark: Color
) {
    NAVY_CRIMSON(
        id = "navy_crimson",
        label = "Navy & Merah",
        subtitle = "Identitas default NusaReport",
        primaryLight = NusaNavy,
        secondaryLight = NusaCrimson,
        primaryDark = Color(0xFF8AB8F0),
        secondaryDark = Color(0xFFFF6B76)
    ),
    ROYAL_BLUE(
        id = "royal_blue",
        label = "Biru Nusantara",
        subtitle = "Nuansa koran digital klasik",
        primaryLight = RoyalBluePrimary,
        secondaryLight = RoyalBlueAccent,
        primaryDark = Color(0xFF90CAF9),
        secondaryDark = Color(0xFFFFB74D)
    ),
    EDITORIAL_RED(
        id = "editorial_red",
        label = "Merah Redaksi",
        subtitle = "Tegas ala breaking news",
        primaryLight = EditorialRedPrimary,
        secondaryLight = EditorialRedAccent,
        primaryDark = Color(0xFFEF9A9A),
        secondaryDark = Color(0xFF9FA8DA)
    ),
    EMERALD_PRESS(
        id = "emerald_press",
        label = "Hijau Zamrud",
        subtitle = "Khas data ekonomi & agraria",
        primaryLight = EmeraldPressPrimary,
        secondaryLight = EmeraldPressAccent,
        primaryDark = Color(0xFF80CBC4),
        secondaryDark = Color(0xFFFCD34D)
    );

    companion object {
        fun fromId(id: String): BrandThemePreset =
            entries.firstOrNull { it.id == id } ?: NAVY_CRIMSON
    }
}

private val NusaShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun NusaReportTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    preset: BrandThemePreset = BrandThemePreset.NAVY_CRIMSON,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = preset.primaryDark,
            onPrimary = Color(0xFF071B33),
            primaryContainer = Color(0xFF17365D),
            onPrimaryContainer = Color(0xFFDDE9FA),
            secondary = preset.secondaryDark,
            onSecondary = Color(0xFF2D060A),
            secondaryContainer = Color(0xFF4F161D),
            onSecondaryContainer = Color(0xFFFFDADE),
            tertiary = NusaGold,
            background = SurfaceDark,
            onBackground = TextPrimaryDark,
            surface = SurfaceCardDark,
            onSurface = TextPrimaryDark,
            surfaceVariant = SurfaceVariantDark,
            onSurfaceVariant = TextSecondaryDark,
            outline = OutlineDark
        )
    } else {
        lightColorScheme(
            primary = preset.primaryLight,
            onPrimary = Color.White,
            primaryContainer = NusaNavyContainer,
            onPrimaryContainer = preset.primaryLight,
            secondary = preset.secondaryLight,
            onSecondary = Color.White,
            secondaryContainer = NusaCrimsonContainer,
            onSecondaryContainer = preset.secondaryLight,
            tertiary = NusaGold,
            tertiaryContainer = NusaGoldContainer,
            background = SurfaceLight,
            onBackground = TextPrimaryLight,
            surface = SurfaceCardLight,
            onSurface = TextPrimaryLight,
            surfaceVariant = SurfaceVariantLight,
            onSurfaceVariant = TextSecondaryLight,
            outline = OutlineLight
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NusaTypography,
        shapes = NusaShapes,
        content = content
    )
}
