package com.route.sizzle.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.unit.dp

object AppTheme {

    val SizzleColorScheme = lightColorScheme(
        // Primary Brand (Deep Navy / Route)
        primary = AppColors.Route,
        onPrimary = AppColors.Surface,
        primaryContainer = AppColors.Ice,
        onPrimaryContainer = AppColors.RouteDeep,
        inversePrimary = AppColors.FocusHalo,

        // Secondary Accent (Cobalt / Cool Architectural Slate)
        secondary = AppColors.Cobalt,
        onSecondary = AppColors.Surface,
        secondaryContainer = AppColors.IceBorder,
        onSecondaryContainer = AppColors.Ink900,

        // Tertiary Accent (Favorites / Rose)
        tertiary = AppColors.FavoriteRose,
        onTertiary = AppColors.Surface,
        tertiaryContainer = AppColors.FavoriteSoft,
        onTertiaryContainer = AppColors.Ink900,

        // Backgrounds & Surfaces (Clean White & Cool Mist)
        background = AppColors.Mist,
        onBackground = AppColors.Ink900,
        surface = AppColors.Surface,
        onSurface = AppColors.Ink900,
        surfaceVariant = AppColors.Mist,
        onSurfaceVariant = AppColors.Ink500,
        surfaceTint = AppColors.Route,
        inverseSurface = AppColors.Ink900,
        inverseOnSurface = AppColors.Mist,

        // Material 3 Surface Elevation Containers (Progressively tinted cool navy-gray)
        surfaceBright = AppColors.Surface,
        surfaceDim = AppColors.Line,
        surfaceContainerLowest = AppColors.Surface,
        surfaceContainerLow = AppColors.Mist,
        surfaceContainer = AppColors.SkeletonBase,
        surfaceContainerHigh = AppColors.DetailHeroSkeletonTop,
        surfaceContainerHighest = AppColors.SkeletonHighlight,

        // Errors & Destructive States
        error = AppColors.Danger,
        onError = AppColors.Surface,
        errorContainer = AppColors.ErrorSoft,
        onErrorContainer = AppColors.Danger,

        // Borders & Dividers
        outline = AppColors.Ink400,
        outlineVariant = AppColors.Line,
        scrim = AppColors.Ink900,
    )

    val AppShapes = Shapes(
        extraSmall = RoundedCornerShape(size = 4.dp),
        small = RoundedCornerShape(size = 8.dp),
        medium = RoundedCornerShape(size = 12.dp),
        large = RoundedCornerShape(size = 16.dp),
        extraLarge = RoundedCornerShape(size = 24.dp),
    )
}