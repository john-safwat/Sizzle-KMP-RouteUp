package com.route.sizzle.features.meals.presentation.details

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.route.sizzle.core.network.Resources
import com.route.sizzle.core.network.Status
import com.route.sizzle.core.theme.AppColors
import com.route.sizzle.core.theme.AppTheme
import com.route.sizzle.core.theme.AppTypo
import com.route.sizzle.features.meals.domain.entities.Ingredient
import com.route.sizzle.features.meals.domain.entities.Meal
import com.route.sizzle.features.meals.presentation.composables.IngredientRow
import com.route.sizzle.features.meals.presentation.composables.OverlayButton
import com.route.sizzle.features.meals.presentation.composables.RecipeTag
import com.route.sizzle.features.meals.presentation.composables.RecipeTagVariant
import com.route.sizzle.features.meals.presentation.composables.RouteToast
import com.route.sizzle.features.meals.presentation.composables.StateBlock
import com.route.sizzle.features.meals.presentation.composables.rememberSkeletonShimmerBrush
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import sizzle.shared.generated.resources.Res
import sizzle.shared.generated.resources.ic_back
import sizzle.shared.generated.resources.ic_check
import sizzle.shared.generated.resources.ic_heart_filled
import sizzle.shared.generated.resources.ic_heart_outlined
import sizzle.shared.generated.resources.ic_plate_fallback
import sizzle.shared.generated.resources.ic_state_network_error
import sizzle.shared.generated.resources.ic_youtube

private val HeroBaseHeight = 274.dp
private val SkeletonIngredientShape = RoundedCornerShape(14.dp)
private val YoutubeButtonShape = RoundedCornerShape(14.dp)
private const val TOAST_AUTO_DISMISS_MS = 1900L

@Composable
fun DetailsView(
    id: String,
    onBackClick: () -> Unit,
) {
    val viewModel = koinViewModel<DetailsViewModel>()
    val state by viewModel.stateFlow.collectAsState()
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(id) {
        viewModel.doAction(DetailsEvents.GetMealById(id))
    }

    LaunchedEffect(state.toast?.id) {
        if (state.toast != null) {
            delay(TOAST_AUTO_DISMISS_MS)
            viewModel.doAction(DetailsEvents.DismissToast)
        }
    }

    DetailsScreenContent(
        state = state,
        onBackClick = onBackClick,
        onFavoriteClick = { viewModel.doAction(DetailsEvents.ToggleFavorite) },
        onRetryClick = { viewModel.doAction(DetailsEvents.Retry) },
        onWatchYoutubeClick = { url ->
            runCatching { uriHandler.openUri(url) }
        },
    )
}

@Composable
fun DetailsScreenContent(
    state: DetailsState,
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onRetryClick: () -> Unit,
    onWatchYoutubeClick: (String) -> Unit,
) {
    var displayedToast by remember { mutableStateOf<DetailToast?>(null) }
    if (state.toast != null) {
        displayedToast = state.toast
    }

    Scaffold(
        containerColor = AppColors.Mist,
    ) { paddingValues ->
        val topInset = paddingValues.calculateTopPadding()
        val bottomInset = paddingValues.calculateBottomPadding()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Mist),
        ) {
            when (state.mealDetails.status) {
                Status.INIT, Status.LOADING -> {
                    DetailsLoadingContent(
                        topInset = topInset,
                        bottomInset = bottomInset,
                        isFavorite = state.isFavorite,
                        onBackClick = onBackClick,
                    )
                }

                Status.FAIL -> {
                    DetailsErrorContent(
                        topInset = topInset,
                        bottomInset = bottomInset,
                        onBackClick = onBackClick,
                        onRetryClick = onRetryClick,
                    )
                }

                Status.SUCCESS -> {
                    val meal = state.mealDetails.data
                    if (meal == null) {
                        DetailsErrorContent(
                            topInset = topInset,
                            bottomInset = bottomInset,
                            onBackClick = onBackClick,
                            onRetryClick = onRetryClick,
                        )
                    } else {
                        DetailsLoadedContent(
                            meal = meal,
                            isFavorite = state.isFavorite,
                            topInset = topInset,
                            bottomInset = bottomInset,
                            onBackClick = onBackClick,
                            onFavoriteClick = onFavoriteClick,
                            onWatchYoutubeClick = onWatchYoutubeClick,
                        )
                    }
                }
            }

            // Floating ROUTE™ Toast feedback (fade + 20dp rise, 240ms)
            val toastRisePx = with(LocalDensity.current) { 20.dp.roundToPx() }
            AnimatedVisibility(
                visible = state.toast != null,
                enter = fadeIn(animationSpec = tween(durationMillis = 240)) +
                    slideInVertically(animationSpec = tween(durationMillis = 240)) { toastRisePx },
                exit = fadeOut(animationSpec = tween(durationMillis = 200)) +
                    slideOutVertically(animationSpec = tween(durationMillis = 200)) { toastRisePx },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = bottomInset + 24.dp),
            ) {
                displayedToast?.let { toast ->
                    when (toast.type) {
                        DetailToastType.SAVED -> RouteToast(
                            message = toast.message,
                            icon = Res.drawable.ic_heart_filled,
                            iconTint = AppColors.ToastHeartRose,
                        )

                        DetailToastType.REMOVED -> RouteToast(
                            message = toast.message,
                            icon = Res.drawable.ic_check,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailsLoadedContent(
    meal: Meal,
    isFavorite: Boolean,
    topInset: Dp,
    bottomInset: Dp,
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onWatchYoutubeClick: (String) -> Unit,
) {
    val listState = rememberLazyListState()
    val heroCollapseThresholdPx = with(LocalDensity.current) { 180.dp.roundToPx() }
    val isScrolledPastHero by remember(heroCollapseThresholdPx) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 ||
                listState.firstVisibleItemScrollOffset > heroCollapseThresholdPx
        }
    }
    val topBarAlpha by animateFloatAsState(
        targetValue = if (isScrolledPastHero) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "detail_top_bar_alpha",
    )

    val metadataItems = remember(meal.ingredients.size, meal.area, meal.youtubeUrl) {
        buildList {
            if (meal.ingredients.isNotEmpty()) {
                val count = meal.ingredients.size
                add(if (count == 1) "1 ingredient" else "$count ingredients")
            }
            meal.area?.takeIf { it.isNotBlank() }?.let(::add)
            if (!meal.youtubeUrl.isNullOrBlank()) {
                add("Video guide")
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = bottomInset + 28.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Mist),
        ) {
            // Hero food photograph with top contrast veil & bottom Mist melt veil
            item(key = "detail_hero") {
                DetailHeroPhoto(
                    imageUrl = meal.image,
                    contentDescription = meal.name,
                    topInset = topInset,
                )
            }

            // Recipe Title, Tag Pills, and Metadata Strip
            item(key = "detail_header_meta") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, top = 6.dp, end = 20.dp),
                ) {
                    Text(
                        text = meal.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = AppColors.Ink900,
                    )

                    val hasTags = !meal.category.isNullOrBlank() ||
                        !meal.areaBadgeLabel.isNullOrBlank() ||
                        meal.displayTags.isNotEmpty()

                    if (hasTags) {
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            meal.category?.takeIf { it.isNotBlank() }?.let { category ->
                                RecipeTag(
                                    label = category,
                                    variant = RecipeTagVariant.SOLID,
                                )
                            }
                            meal.areaBadgeLabel?.let { areaLabel ->
                                RecipeTag(
                                    label = areaLabel,
                                    variant = RecipeTagVariant.SOFT,
                                )
                            }
                            meal.displayTags.forEach { tag ->
                                RecipeTag(
                                    label = tag,
                                    variant = RecipeTagVariant.SOFT,
                                )
                            }
                        }
                    }

                    if (metadataItems.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            metadataItems.forEachIndexed { index, item ->
                                if (index > 0) {
                                    Text(
                                        text = "·",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        color = AppColors.Ink500,
                                    )
                                }
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = AppColors.Ink500,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                }
            }

            // Ingredients Section
            if (meal.ingredients.isNotEmpty()) {
                item(key = "detail_ingredients_heading") {
                    Text(
                        text = "Ingredients",
                        style = MaterialTheme.typography.titleMedium,
                        color = AppColors.Ink900,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 10.dp),
                    )
                }

                itemsIndexed(
                    items = meal.ingredients,
                    key = { index, ingredient -> "ingredient_${index}_${ingredient.name}" },
                ) { index, ingredient ->
                    val isLast = index == meal.ingredients.lastIndex
                    IngredientRow(
                        ingredient = ingredient,
                        modifier = Modifier.padding(
                            start = 20.dp,
                            end = 20.dp,
                            bottom = if (isLast) 18.dp else 8.dp,
                        ),
                    )
                }
            }

            // Instructions Section
            val instructions = meal.instructions?.takeIf { it.isNotBlank() }
            if (instructions != null) {
                item(key = "detail_instructions") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                    ) {
                        Text(
                            text = "Instructions",
                            style = MaterialTheme.typography.titleMedium,
                            color = AppColors.Ink900,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = instructions,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppColors.Ink700,
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }

            // Conditional Full-Bleed Dark YouTube CTA
            val youtubeUrl = meal.youtubeUrl?.takeIf { it.isNotBlank() }
            if (youtubeUrl != null) {
                item(key = "detail_youtube_cta") {
                    WatchOnYoutubeButton(
                        onClick = { onWatchYoutubeClick(youtubeUrl) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                    )
                }
            }
        }

        // Pinned Top Overlay Bar (transparent over hero, gently solidifies when scrolled)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
        ) {
            if (topBarAlpha > 0f) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(topBarAlpha)
                        .background(AppColors.Mist.copy(alpha = 0.96f)),
                ) {
                    Spacer(modifier = Modifier.height(topInset + 72.dp))
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = AppColors.Line,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = topInset + 16.dp,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 12.dp,
                    ),
            ) {
                OverlayButton(
                    icon = Res.drawable.ic_back,
                    contentDescription = "Back",
                    onClick = onBackClick,
                    iconSize = 20.dp,
                )

                Text(
                    text = meal.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = AppColors.Ink900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                        .alpha(topBarAlpha),
                )

                OverlayButton(
                    icon = if (isFavorite) Res.drawable.ic_heart_filled else Res.drawable.ic_heart_outlined,
                    contentDescription = if (isFavorite) "Remove from saved" else "Save recipe",
                    onClick = onFavoriteClick,
                    iconSize = 18.dp,
                )
            }
        }
    }
}

@Composable
private fun DetailHeroPhoto(
    imageUrl: String,
    contentDescription: String,
    topInset: Dp,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(HeroBaseHeight + topInset)
            .background(AppColors.Ice),
    ) {
        if (imageUrl.isBlank()) {
            DetailHeroFallback()
        } else {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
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
                    DetailHeroFallback()
                },
            )
        }

        // Top veil for status bar & floating Back/Heart overlay contrast
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp + topInset)
                .align(Alignment.TopCenter)
                .background(AppColors.HeroTopVeil),
        )

        // Bottom veil melting hero photo seamlessly into Mist canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp)
                .align(Alignment.BottomCenter)
                .background(AppColors.HeroBottomVeil),
        )
    }
}

@Composable
private fun DetailHeroFallback() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Ice),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_plate_fallback),
            contentDescription = null,
            modifier = Modifier.size(52.dp),
        )
    }
}

@Composable
private fun WatchOnYoutubeButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        shape = YoutubeButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = AppColors.RouteDeep,
            contentColor = AppColors.Surface,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp),
        modifier = modifier
            .height(50.dp)
            .shadow(
                elevation = 8.dp,
                shape = YoutubeButtonShape,
                ambientColor = AppColors.RouteDeep.copy(alpha = 0.28f),
                spotColor = AppColors.RouteDeep.copy(alpha = 0.28f),
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(
                painter = painterResource(Res.drawable.ic_youtube),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = "Watch on YouTube",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp,
                ),
                color = AppColors.Surface,
            )
        }
    }
}

@Composable
private fun DetailsLoadingContent(
    topInset: Dp,
    bottomInset: Dp,
    isFavorite: Boolean,
    onBackClick: () -> Unit,
) {
    val shimmer = rememberSkeletonShimmerBrush()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Mist),
    ) {
        // Hero skeleton matching S-11 (.detail-skel-hero)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(HeroBaseHeight + topInset)
                .background(AppColors.DetailHeroSkeletonGradient),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.35f)
                    .background(shimmer),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp)
                    .align(Alignment.BottomCenter)
                    .background(AppColors.HeroBottomVeil),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(top = topInset + 16.dp, start = 16.dp, end = 16.dp),
            ) {
                OverlayButton(
                    icon = Res.drawable.ic_back,
                    contentDescription = "Back",
                    onClick = onBackClick,
                    iconSize = 20.dp,
                )
                OverlayButton(
                    icon = if (isFavorite) Res.drawable.ic_heart_filled else Res.drawable.ic_heart_outlined,
                    contentDescription = "Favorite",
                    onClick = {},
                    iconSize = 18.dp,
                    enabled = false,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 20.dp,
                    top = 6.dp,
                    end = 20.dp,
                    bottom = bottomInset + 24.dp,
                ),
        ) {
            Text(
                text = "Loading recipe...",
                style = MaterialTheme.typography.headlineMedium,
                color = AppColors.Ink500,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3 Tag pill skeletons
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(74.dp)
                        .height(26.dp)
                        .clip(CircleShape)
                        .background(shimmer),
                )
                Box(
                    modifier = Modifier
                        .width(118.dp)
                        .height(26.dp)
                        .clip(CircleShape)
                        .background(shimmer),
                )
                Box(
                    modifier = Modifier
                        .width(62.dp)
                        .height(26.dp)
                        .clip(CircleShape)
                        .background(shimmer),
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 3 Ingredient row skeletons
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(SkeletonIngredientShape)
                            .background(AppColors.SkeletonBase)
                            .border(
                                width = 1.dp,
                                color = AppColors.Line,
                                shape = SkeletonIngredientShape,
                            ),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(0.55f)
                                .background(shimmer),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 3 Instruction line skeletons
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.97f)
                        .height(11.dp)
                        .clip(CircleShape)
                        .background(shimmer),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .height(11.dp)
                        .clip(CircleShape)
                        .background(shimmer),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.63f)
                        .height(11.dp)
                        .clip(CircleShape)
                        .background(shimmer),
                )
            }
        }
    }
}

@Composable
private fun DetailsErrorContent(
    topInset: Dp,
    bottomInset: Dp,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Mist),
    ) {
        OverlayButton(
            icon = Res.drawable.ic_back,
            contentDescription = "Back",
            onClick = onBackClick,
            iconSize = 20.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = topInset + 16.dp, start = 16.dp),
        )

        StateBlock(
            icon = Res.drawable.ic_state_network_error,
            title = "Couldn’t reach the kitchen",
            description = "TheMealDB didn’t respond. Check your connection and try again.",
            isError = true,
            actionLabel = "Try again",
            onActionClick = onRetryClick,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = bottomInset + 48.dp),
        )
    }
}

@Preview
@Composable
private fun DetailsLoadedPreview() {
    MaterialTheme(
        colorScheme = AppTheme.SizzleColorScheme,
        shapes = AppTheme.AppShapes,
        typography = AppTypo(),
    ) {
        DetailsScreenContent(
            state = DetailsState(
                mealDetails = Resources.Success(
                    Meal(
                        id = "52772",
                        name = "Teriyaki Chicken Casserole",
                        image = "",
                        area = "Japanese",
                        category = "Chicken",
                        instructions = "Preheat oven to 350° F. Spray a 9x13-inch baking pan with non-stick spray.\n\nCombine soy sauce, 1/2 cup water, brown sugar, ginger and garlic in a small saucepan and cover. Bring to a boil over medium heat. Remove lid and cook for one minute once boiling.",
                        tags = listOf("Meat", "Casserole"),
                        youtubeUrl = "https://www.youtube.com/watch?v=4aZr5hZXP_s",
                        ingredients = listOf(
                            Ingredient("Soy Sauce", "3/4 cup"),
                            Ingredient("Water", "1/2 cup"),
                            Ingredient("Brown Sugar", "1/4 cup"),
                            Ingredient("Ground Ginger", "1/2 tsp"),
                            Ingredient("Corn Starch", "4 Tbsp"),
                        ),
                    ),
                ),
                isFavorite = true,
            ),
            onBackClick = {},
            onFavoriteClick = {},
            onRetryClick = {},
            onWatchYoutubeClick = {},
        )
    }
}

@Preview
@Composable
private fun DetailsLoadingPreview() {
    MaterialTheme(
        colorScheme = AppTheme.SizzleColorScheme,
        shapes = AppTheme.AppShapes,
        typography = AppTypo(),
    ) {
        DetailsScreenContent(
            state = DetailsState(mealDetails = Resources.Loading()),
            onBackClick = {},
            onFavoriteClick = {},
            onRetryClick = {},
            onWatchYoutubeClick = {},
        )
    }
}

@Preview
@Composable
private fun DetailsErrorPreview() {
    MaterialTheme(
        colorScheme = AppTheme.SizzleColorScheme,
        shapes = AppTheme.AppShapes,
        typography = AppTypo(),
    ) {
        DetailsScreenContent(
            state = DetailsState(mealDetails = Resources.Fail(RuntimeException("Offline"))),
            onBackClick = {},
            onFavoriteClick = {},
            onRetryClick = {},
            onWatchYoutubeClick = {},
        )
    }
}
