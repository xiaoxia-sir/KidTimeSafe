package com.kidtimesafe.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val ParentColorScheme = lightColorScheme(
    primary = ParentBlue,
    onPrimary = ParentSurface,
    primaryContainer = ParentBlueLight,
    secondary = ParentBlueDark,
    background = ParentBackground,
    surface = ParentSurface,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

private val ChildColorScheme = lightColorScheme(
    primary = ChildOrange,
    onPrimary = ParentSurface,
    primaryContainer = ChildOrangeLight,
    secondary = ChildGreen,
    background = ChildBackground,
    surface = ParentSurface,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun KidTimeSafeTheme(
    isChildMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (isChildMode) ChildColorScheme else ParentColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
