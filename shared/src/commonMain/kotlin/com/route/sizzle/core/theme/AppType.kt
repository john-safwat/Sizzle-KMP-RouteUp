package com.route.sizzle.core.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import sizzle.shared.generated.resources.PlusJakartaSans_Bold
import sizzle.shared.generated.resources.PlusJakartaSans_Medium
import sizzle.shared.generated.resources.PlusJakartaSans_Regular
import sizzle.shared.generated.resources.PlusJakartaSans_SemiBold
import sizzle.shared.generated.resources.Res
import sizzle.shared.generated.resources.SpaceGrotesk_Bold

@Composable
fun AppTypo(): Typography {

    val displayFamily = FontFamily(
        Font(Res.font.SpaceGrotesk_Bold, FontWeight.Bold),
    )

    val bodyFamily = FontFamily(
        Font(Res.font.PlusJakartaSans_Regular, FontWeight.Normal),
        Font(Res.font.PlusJakartaSans_Medium, FontWeight.Medium),
        Font(Res.font.PlusJakartaSans_SemiBold, FontWeight.SemiBold),
        Font(Res.font.PlusJakartaSans_Bold, FontWeight.Bold),
    )

    return Typography(
        // H1 · Recipe title (24sp / 1.18 / -0.025em)
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 28.sp,
            letterSpacing = (-0.6).sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 28.sp,
            letterSpacing = (-0.6).sp,
        ),
        // H2 · Section title: "Popular picks" (19sp)
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            lineHeight = 23.sp,
            letterSpacing = (-0.38).sp,
        ),
        // H3 · Sub-section: "Ingredients", "Instructions" (16.5sp)
        titleMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.5.sp,
            lineHeight = 21.sp,
            letterSpacing = (-0.25).sp,
        ),
        // Card title (14sp)
        titleSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            lineHeight = 17.5.sp,
            letterSpacing = (-0.21).sp,
        ),
        // Search input & primary controls (14sp)
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        // Body · Recipe instructions (13.5sp / 1.72)
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = 23.sp,
        ),
        // Chip & ingredient names (13sp–13.5sp)
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        ),
        // Caption, counts, M3 Nav labels (12sp)
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 15.sp,
        ),
        // Tag pills & header eyebrow (11.5sp)
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            lineHeight = 14.sp,
        ),
    )
}