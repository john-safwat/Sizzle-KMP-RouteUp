package com.route.sizzle.features.meals.presentation.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.route.sizzle.core.theme.AppColors
import com.route.sizzle.features.meals.domain.entities.Meal
import org.jetbrains.compose.resources.painterResource
import sizzle.shared.generated.resources.Res
import sizzle.shared.generated.resources.ic_heart_filled
import sizzle.shared.generated.resources.ic_heart_outlined
import sizzle.shared.generated.resources.ic_plate_fallback

private val MealCardShape = RoundedCornerShape(18.dp)

@Composable
fun MealCard(
    meal: Meal,
    isFavorite: Boolean = false,
    onMealClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onMealClick,
        shape = MealCardShape,
        color = AppColors.Surface,
        border = BorderStroke(1.dp, AppColors.Line),
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = MealCardShape,
                ambientColor = AppColors.Route.copy(alpha = 0.14f),
                spotColor = AppColors.Route.copy(alpha = 0.14f),
            ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .background(AppColors.Ice),
            ) {
                if (meal.image.isBlank()) {
                    MealImageFallback()
                } else {
                    SubcomposeAsyncImage(
                        model = meal.image,
                        contentDescription = meal.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(rememberSkeletonShimmerBrush()),
                            )
                        },
                        error = {
                            MealImageFallback()
                        },
                    )
                }

                // 34dp visual favorite circle centered inside a 44dp touch target (4dp + 5dp = 9dp inset)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onFavoriteClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = AppColors.Surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isFavorite) {
                                AppColors.FavoriteRose.copy(alpha = 0.18f)
                            } else {
                                AppColors.Route.copy(alpha = 0.10f)
                            },
                        ),
                        shadowElevation = 3.dp,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(
                                    if (isFavorite) Res.drawable.ic_heart_filled else Res.drawable.ic_heart_outlined,
                                ),
                                contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, top = 11.dp, end = 12.dp, bottom = 13.dp),
            ) {
                Text(
                    text = meal.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = AppColors.Ink900,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(5.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(AppColors.Cobalt),
                    )
                    Text(
                        text = meal.subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 14.sp,
                        ),
                        color = AppColors.Ink500,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun MealImageFallback() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Ice),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_plate_fallback),
            contentDescription = null,
            modifier = Modifier.size(36.dp),
        )
    }
}

@Composable
fun MealCardSkeleton(
    modifier: Modifier = Modifier,
) {
    val shimmer = rememberSkeletonShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(224.dp)
            .clip(MealCardShape)
            .background(AppColors.SkeletonBase),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
                .background(shimmer),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(shimmer),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.46f)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(shimmer),
            )
        }
    }
}
