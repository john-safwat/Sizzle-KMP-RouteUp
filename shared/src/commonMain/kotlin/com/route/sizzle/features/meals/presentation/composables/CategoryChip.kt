package com.route.sizzle.features.meals.presentation.composables

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.route.sizzle.core.theme.AppColors
import com.route.sizzle.features.meals.domain.entities.Category

@Composable
fun CategoryChip(
    category: Category,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) AppColors.Route else AppColors.Surface,
        animationSpec = tween(durationMillis = 180),
        label = "chip_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) AppColors.Route else AppColors.Line,
        animationSpec = tween(durationMillis = 180),
        label = "chip_border",
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) AppColors.Surface else AppColors.Ink900,
        animationSpec = tween(durationMillis = 180),
        label = "chip_label",
    )

    val shadowModifier = if (isSelected) {
        Modifier.shadow(
            elevation = 6.dp,
            shape = CircleShape,
            ambientColor = AppColors.Route.copy(alpha = 0.24f),
            spotColor = AppColors.Route.copy(alpha = 0.24f),
        )
    } else {
        Modifier.shadow(
            elevation = 1.dp,
            shape = CircleShape,
            ambientColor = AppColors.Route.copy(alpha = 0.06f),
            spotColor = AppColors.Route.copy(alpha = 0.06f),
        )
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        modifier = modifier
            .then(shadowModifier)
            .height(36.dp)
            .clip(CircleShape)
            .background(containerColor)
            .border(width = 1.dp, color = borderColor, shape = CircleShape)
            .clickable(onClick = onClick)
            .padding(start = 5.dp, end = 13.dp, top = 4.dp, bottom = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(AppColors.Ice)
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) AppColors.Surface else AppColors.Line,
                    shape = CircleShape,
                ),
        ) {
            AsyncImage(
                model = category.image,
                contentDescription = category.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Text(
            text = category.name,
            style = MaterialTheme.typography.labelLarge,
            color = labelColor,
            maxLines = 1,
        )
    }
}

@Composable
fun CategoryChipSkeleton(
    modifier: Modifier = Modifier,
) {
    val shimmer = rememberSkeletonShimmerBrush()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .height(36.dp)
            .clip(CircleShape)
            .background(AppColors.SkeletonBase)
            .padding(start = 6.dp, end = 14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(shimmer),
        )
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(10.dp)
                .clip(CircleShape)
                .background(shimmer),
        )
    }
}
