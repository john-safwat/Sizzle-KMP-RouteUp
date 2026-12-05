package com.route.sizzle.core.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object AppColors {
    // Brand
    val Route = Color(0xFF0C247A)
    val RouteDeep = Color(0xFF071754)
    val RouteLight = Color(0xFF1637A8)
    val Cobalt = Color(0xFF1D4ED8)
    val Ice = Color(0xFFE6EEFF)
    val IceBorder = Color(0xFFC8DAFF)
    val Mist = Color(0xFFF5F7FC)

    // Cool Architectural Neutrals (navy-tinted)
    val Ink900 = Color(0xFF0A122A)
    val Ink700 = Color(0xFF2B3654)
    val Ink500 = Color(0xFF526082)
    val Ink400 = Color(0xFF647494)
    val Ink300 = Color(0xFF96A3BE)
    val Line = Color(0xFFDCE3F2)
    val LineStrong = Color(0xFFB7C4DE)
    val Surface = Color(0xFFFFFFFF)

    // Semantics
    val FavoriteRose = Color(0xFFE11D48)
    val FavoriteSoft = Color(0xFFFFE4EC)
    val Success = Color(0xFF0F7B4B)
    val Warning = Color(0xFFA35B00)
    val Danger = Color(0xFFC82333)
    val ErrorSoft = Color(0xFFFEECEE)
    val ErrorBorder = Color(0xFFFAC8CE)
    val DiceAmber = Color(0xFFFFB81C)

    // Header & Accents
    val HeaderSubtitle = Color(0xFFD7E3FF)
    val FocusHalo = Color(0xFF93C5FD)
    val DragHandle = Color(0xFFC6D1E8)

    // Skeletons
    val SkeletonBase = Color(0xFFE7EDF8)
    val SkeletonHighlight = Color(0xFFD5E0F5)
    val DetailHeroSkeletonTop = Color(0xFFDCE4F5)
    val DetailHeroSkeletonMid = Color(0xFFCBD7F0)

    // Toast Accents
    val ToastHeartRose = Color(0xFFFB7185)
    val ToastInfoBlue = Color(0xFF93C5FD)
    val ToastErrorRose = Color(0xFFFDA4AF)

    val HeaderGradient = Brush.linearGradient(
        colorStops = arrayOf(
            0.0f to RouteLight,
            0.55f to Route,
            1.0f to RouteDeep,
        ),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
    )


    val HeroTopVeil = Brush.verticalGradient(
        colors = listOf(
            RouteDeep.copy(alpha = 0.42f),
            RouteDeep.copy(alpha = 0f),
        ),
    )

    val HeroBottomVeil = Brush.verticalGradient(
        colors = listOf(
            Mist.copy(alpha = 0f),
            Mist,
        ),
    )

    val DetailHeroSkeletonGradient = Brush.verticalGradient(
        colorStops = arrayOf(
            0.0f to DetailHeroSkeletonTop,
            0.55f to DetailHeroSkeletonMid,
            1.0f to Mist,
        ),
    )
}