package com.campusstay.newcampusstay.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

@Composable
fun CampusStayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = CS.Lime, onPrimary = CS.Ink,
            secondary = CS.Violet, onSecondary = CS.Ink,
            tertiary = CS.Coral,
            background = CS.Night, onBackground = CS.Cream,
            surface = CS.Card, onSurface = CS.Cream,
            surfaceVariant = CS.Raised, onSurfaceVariant = CS.Soft,
            outline = CS.Line,
        ),
        typography = CampusTypography,
        content = content,
    )
}
