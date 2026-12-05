package com.route.sizzle.features.meals.presentation.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.route.sizzle.core.theme.AppColors
import com.route.sizzle.features.meals.domain.entities.Ingredient

private val IngredientRowShape = RoundedCornerShape(14.dp)
private val IngredientThumbShape = RoundedCornerShape(10.dp)

@Composable
fun IngredientRow(
    ingredient: Ingredient,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = IngredientRowShape,
        color = AppColors.Surface,
        border = BorderStroke(1.dp, AppColors.Line),
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = IngredientRowShape,
                ambientColor = AppColors.Route.copy(alpha = 0.08f),
                spotColor = AppColors.Route.copy(alpha = 0.08f),
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .padding(start = 10.dp, top = 8.dp, end = 14.dp, bottom = 8.dp),
        ) {
            IngredientThumbnail(
                imageUrl = ingredient.imageUrl,
                contentDescription = ingredient.displayName,
            )

            Text(
                text = ingredient.displayName,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 18.sp,
                ),
                color = AppColors.Ink900,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            val measure = ingredient.measure?.trim().orEmpty()
            if (measure.isNotEmpty()) {
                Text(
                    text = measure,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 18.sp,
                        fontFeatureSettings = "tnum",
                    ),
                    color = AppColors.Route,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun IngredientThumbnail(
    imageUrl: String,
    contentDescription: String,
) {
    if (imageUrl.isBlank()) {
        Spacer(modifier = Modifier.size(38.dp))
        return
    }

    SubcomposeAsyncImage(
        model = imageUrl,
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = Modifier.size(38.dp),
        loading = {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(IngredientThumbShape)
                    .background(rememberSkeletonShimmerBrush()),
            )
        },
        success = {
            val scope = this
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(IngredientThumbShape)
                    .background(AppColors.Mist)
                    .border(
                        width = 1.dp,
                        color = AppColors.Line,
                        shape = IngredientThumbShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                scope.SubcomposeAsyncImageContent(
                    modifier = Modifier.size(32.dp),
                )
            }
        },
        error = {
            // Missing ingredient image hidden cleanly while row holds exact height and alignment
            Spacer(modifier = Modifier.size(38.dp))
        },
    )
}
