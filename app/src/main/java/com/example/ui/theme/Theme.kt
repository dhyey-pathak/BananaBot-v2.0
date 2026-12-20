package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BananabotDarkColorScheme = darkColorScheme(
    primary = BananaYellow,
    onPrimary = BananaBgDeep,
    primaryContainer = BananaNewChatBg,
    onPrimaryContainer = BananaYellowBright,
    secondary = BananaAmber,
    onSecondary = BananaPaperLight,
    secondaryContainer = BananaPaper,
    onSecondaryContainer = BananaInk,
    tertiary = BananaGreen,
    onTertiary = BananaBgDeep,
    background = BananaBg,
    onBackground = BananaText,
    surface = BananaSidebar,
    onSurface = BananaText,
    surfaceVariant = BananaParchment,
    onSurfaceVariant = BananaInkMuted,
    outline = BananaLine,
    outlineVariant = BananaLineSubtle,
    error = BananaError,
    onError = BananaBgDeep
)

private val BananabotShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(19.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun BananabotTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BananabotDarkColorScheme,
        typography = BananabotTypography,
        shapes = BananabotShapes,
        content = content
    )
}
