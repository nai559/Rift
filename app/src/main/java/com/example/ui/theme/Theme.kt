package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class RiftSemanticColors(
    val physical: Color,
    val physicalContainer: Color,
    val magic: Color,
    val magicContainer: Color,
    val sustain: Color,
    val sustainContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val blueSide: Color,
    val redSide: Color,
    val goldAccent: Color,
    val tierSPlus: Color,
    val tierS: Color,
    val tierA: Color,
    val cardElevated: Color
)

private val DarkSemanticColors = RiftSemanticColors(
    physical = PhysicalCrimson,
    physicalContainer = PhysicalCrimsonContainer,
    magic = MagicViolet,
    magicContainer = MagicVioletContainer,
    sustain = SustainEmerald,
    sustainContainer = SustainEmeraldContainer,
    warning = WarningAmber,
    warningContainer = WarningAmberContainer,
    blueSide = BlueTeamAccent,
    redSide = RedTeamAccent,
    goldAccent = HextechGoldBright,
    tierSPlus = TierSPlusGold,
    tierS = TierSCyan,
    tierA = TierAEmerald,
    cardElevated = ObsidianElevated
)

private val LightSemanticColors = RiftSemanticColors(
    physical = Color(0xFFBE123C),
    physicalContainer = Color(0xFFFFE4E6),
    magic = Color(0xFF7E22CE),
    magicContainer = Color(0xFFF3E8FF),
    sustain = Color(0xFF047857),
    sustainContainer = Color(0xFFD1FAE5),
    warning = Color(0xFFB45309),
    warningContainer = Color(0xFFFEF3C7),
    blueSide = Color(0xFF0284C7),
    redSide = Color(0xFFE11D48),
    goldAccent = PiltoverGold,
    tierSPlus = Color(0xFFB45309),
    tierS = Color(0xFF0369A1),
    tierA = Color(0xFF047857),
    cardElevated = MarbleCard
)

val LocalRiftColors = staticCompositionLocalOf { DarkSemanticColors }

private val DarkRiftColorScheme = darkColorScheme(
    primary = HextechGold,
    onPrimary = OnHextechGold,
    primaryContainer = HextechGoldContainer,
    onPrimaryContainer = HextechGoldBright,
    secondary = ArcaneCyan,
    onSecondary = OnArcaneCyan,
    secondaryContainer = ArcaneCyanContainer,
    onSecondaryContainer = ArcaneCyanSoft,
    tertiary = RuneViolet,
    onTertiary = OnRuneViolet,
    tertiaryContainer = RuneVioletContainer,
    onTertiaryContainer = Color(0xFFE9D5FF),
    background = ObsidianVoid,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = SlateTextSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianElevated,
    surfaceContainerHighest = Color(0xFF253752),
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
    error = PhysicalCrimson,
    onError = Color.White,
    errorContainer = PhysicalCrimsonContainer,
    onErrorContainer = Color(0xFFFFCBD4)
)

private val LightRiftColorScheme = lightColorScheme(
    primary = PiltoverGold,
    onPrimary = Color.White,
    primaryContainer = PiltoverGoldContainer,
    onPrimaryContainer = Color(0xFF3E2B05),
    secondary = PiltoverCyan,
    onSecondary = Color.White,
    secondaryContainer = PiltoverCyanContainer,
    onSecondaryContainer = Color(0xFF062C43),
    tertiary = PiltoverViolet,
    onTertiary = Color.White,
    tertiaryContainer = PiltoverVioletContainer,
    onTertiaryContainer = Color(0xFF340B59),
    background = MarbleBackground,
    onBackground = InkPrimary,
    surface = MarbleSurface,
    onSurface = InkPrimary,
    surfaceVariant = MarbleCard,
    onSurfaceVariant = InkSecondary,
    outline = MarbleOutline,
    error = Color(0xFFBE123C),
    onError = Color.White
)

private val RiftShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object RiftTheme {
    val colors: RiftSemanticColors
        @Composable
        get() = LocalRiftColors.current
}

@Composable
fun RiftAtlasTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkRiftColorScheme else LightRiftColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalRiftColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RiftTypography,
            shapes = RiftShapes,
            content = content
        )
    }
}
