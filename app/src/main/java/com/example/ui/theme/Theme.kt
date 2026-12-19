package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor

private val LuxuryDarkColorScheme = darkColorScheme(
    primary = RoyalGold,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepGold,
    onPrimaryContainer = ChampagneGold,
    secondary = ChampagneGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = CardHighlight,
    onSecondaryContainer = ChampagneGold,
    tertiary = EmeraldActive,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = IvoryText,
    surface = VoidSurface,
    onSurface = IvoryText,
    surfaceVariant = ElevatedCard,
    onSurfaceVariant = MutedSand,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = VoidSurface,
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = ElevatedCard,
    surfaceContainerHighest = CardHighlight,
    outline = GoldBorderStrong,
    outlineVariant = GoldBorderSubtle,
    error = CrimsonAlert,
    onError = IvoryText,
    errorContainer = CrimsonSurface,
    onErrorContainer = IvoryText
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KingPixargameTheme(
    language: AppLanguage = AppLanguage.EN,
    content: @Composable () -> Unit
) {
    val strings = stringsFor(language)
    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalAppStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = LuxuryDarkColorScheme,
            typography = appTypography(isHindi = language == AppLanguage.HI),
            shapes = AppShapes,
            content = content
        )
    }
}
