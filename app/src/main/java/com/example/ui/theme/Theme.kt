package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FreshMartLightColorScheme = lightColorScheme(
    primary = AmberPrimary,
    onPrimary = SurfaceWhite,
    primaryContainer = AmberSoft,
    onPrimaryContainer = InkPrimary,
    secondary = LimeAccent,
    onSecondary = InkPrimary,
    secondaryContainer = LimeSoft,
    onSecondaryContainer = LimeDeep,
    tertiary = AmberGold,
    onTertiary = InkPrimary,
    background = CanvasBackground,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = CardImageWell,
    onSurfaceVariant = InkSecondary,
    outline = InkPrimary,
    outlineVariant = DividerGrey,
    error = DangerRed,
    onError = SurfaceWhite,
    errorContainer = DangerSoft,
    onErrorContainer = DangerRed,
)

val FreshMartShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun FreshMartPosTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = FreshMartLightColorScheme,
        typography = Typography,
        shapes = FreshMartShapes,
        content = content,
    )
}
