package com.route.sizzle.features.meals.presentation.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.route.sizzle.core.theme.AppColors

enum class RecipeTagVariant {
    SOLID,
    SOFT,
}

@Composable
fun RecipeTag(
    label: String,
    variant: RecipeTagVariant,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = when (variant) {
        RecipeTagVariant.SOLID -> AppColors.Route
        RecipeTagVariant.SOFT -> AppColors.Ice
    }
    val textColor = when (variant) {
        RecipeTagVariant.SOLID -> AppColors.Surface
        RecipeTagVariant.SOFT -> AppColors.Route
    }

    Box(
        modifier = modifier
            .height(26.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .padding(horizontal = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            maxLines = 1,
        )
    }
}
