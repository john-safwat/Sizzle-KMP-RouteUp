package com.route.sizzle.features.meals.presentation.composables

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import com.route.sizzle.core.theme.AppColors

@Composable
fun rememberSkeletonShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "skeleton_shimmer")
    val translateX by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "skeleton_shimmer_x",
    )

    return Brush.linearGradient(
        colors = listOf(
            AppColors.SkeletonBase,
            AppColors.SkeletonHighlight,
            AppColors.SkeletonBase,
        ),
        start = Offset(x = translateX, y = 0f),
        end = Offset(x = translateX + 300f, y = 180f),
    )
}
