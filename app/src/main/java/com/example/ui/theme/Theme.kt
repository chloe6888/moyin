package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MoyunLightColorScheme = lightColorScheme(
    primary = VermilionPrimary,
    onPrimary = OnVermilion,
    primaryContainer = VermilionContainer,
    onPrimaryContainer = OnVermilionContainer,
    secondary = IndigoInkSecondary,
    onSecondary = OnIndigoInk,
    secondaryContainer = IndigoInkContainer,
    onSecondaryContainer = OnIndigoInkContainer,
    tertiary = JadeBambooTertiary,
    onTertiary = OnJadeBamboo,
    tertiaryContainer = JadeBambooContainer,
    onTertiaryContainer = OnJadeBambooContainer,
    background = XuanPaperBg,
    onBackground = DeepInkText,
    surface = XuanPaperBg,
    onSurface = DeepInkText,
    surfaceVariant = RiceSurfaceLow,
    onSurfaceVariant = SoftInkText,
    surfaceContainerLowest = SilkCardSurface,
    surfaceContainerLow = RiceSurfaceLow,
    surfaceContainer = RiceSurfaceHigh,
    surfaceContainerHigh = RiceSurfaceHighest,
    outline = PaperOutline,
    outlineVariant = PaperOutlineVariant,
    error = ErrorCrimson,
    errorContainer = ErrorContainerLight
)

private val MoyunDarkColorScheme = darkColorScheme(
    primary = VermilionPrimaryDark,
    onPrimary = OnVermilionDark,
    primaryContainer = VermilionContainerDark,
    onPrimaryContainer = OnVermilionContainerDark,
    secondary = CeladonSecondaryDark,
    onSecondary = OnCeladonDark,
    secondaryContainer = CeladonContainerDark,
    onSecondaryContainer = OnCeladonContainerDark,
    tertiary = JadeTertiaryDark,
    onTertiary = OnJadeDark,
    tertiaryContainer = JadeContainerDark,
    onTertiaryContainer = OnJadeContainerDark,
    background = InkstoneBgDark,
    onBackground = PaperTextDark,
    surface = InkstoneBgDark,
    onSurface = PaperTextDark,
    surfaceVariant = InkstoneSurfaceDark,
    onSurfaceVariant = MutedPaperTextDark,
    surfaceContainerLowest = InkstoneCardDark,
    surfaceContainerLow = InkstoneSurfaceDark,
    surfaceContainer = InkstoneCardDark,
    surfaceContainerHigh = InkstoneSurfaceHighDark,
    outline = InkOutlineDark,
    outlineVariant = InkOutlineVariantDark
)

val MoyunShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MoyunZhengyinTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MoyunDarkColorScheme else MoyunLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = MoyunShapes,
        content = content
    )
}
