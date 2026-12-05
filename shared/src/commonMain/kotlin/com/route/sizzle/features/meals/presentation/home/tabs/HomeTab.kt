package com.route.sizzle.features.meals.presentation.home.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.route.sizzle.core.network.Status
import com.route.sizzle.core.theme.AppColors
import com.route.sizzle.features.meals.presentation.composables.CategoryChip
import com.route.sizzle.features.meals.presentation.composables.CategoryChipSkeleton
import com.route.sizzle.features.meals.presentation.composables.MealCard
import com.route.sizzle.features.meals.presentation.composables.MealCardSkeleton
import com.route.sizzle.features.meals.presentation.composables.StateBlock
import com.route.sizzle.features.meals.presentation.home.HomeEvents
import com.route.sizzle.features.meals.presentation.home.HomeViewModel
import sizzle.shared.generated.resources.Res
import sizzle.shared.generated.resources.ic_state_network_error
import sizzle.shared.generated.resources.ic_state_search_empty

@Composable
fun HomeTab(viewModel: HomeViewModel, onCardClick: (String) -> Unit) {
    LaunchedEffect(Unit) {
        viewModel.doAction(HomeEvents.LoadCategories)
        viewModel.doAction(HomeEvents.LoadMeals)
    }

    val state by viewModel.stateFlow.collectAsState()

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Mist),
        contentPadding = PaddingValues(top = 18.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Categories Section
        item(
            key = "categories_section",
            span = { GridItemSpan(maxLineSpan) },
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Categories",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                        letterSpacing = (-0.22).sp,
                    ),
                    color = AppColors.Ink900,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )

                Spacer(modifier = Modifier.height(10.dp))

                when (state.categories.status) {
                    Status.INIT, Status.LOADING -> {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(5, key = { "chip_skeleton_$it" }) {
                                CategoryChipSkeleton()
                            }
                        }
                    }

                    Status.SUCCESS -> {
                        val categories = state.categories.data.orEmpty()
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(categories, key = { it.id }) { category ->
                                CategoryChip(
                                    category = category,
                                    isSelected = state.selectedCategory == category.name,
                                    onClick = {
                                        viewModel.doAction(HomeEvents.SelectCategory(category.name))
                                    },
                                )
                            }
                        }
                    }

                    Status.FAIL -> {
                        if (state.meals.status != Status.FAIL) {
                            Row(
                                modifier = Modifier.padding(horizontal = 20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    onClick = { viewModel.doAction(HomeEvents.LoadCategories) },
                                    shape = CircleShape,
                                    color = AppColors.Ice,
                                    border = BorderStroke(1.dp, AppColors.IceBorder),
                                    modifier = Modifier.height(36.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                    ) {
                                        Text(
                                            text = "Couldn't load categories · Tap to retry",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = AppColors.Route,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Decoupled Meals Section Heading + Count
        item(
            key = "meals_section_header",
            span = { GridItemSpan(maxLineSpan) },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = state.mealsSectionTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = AppColors.Ink900,
                )

                if (state.meals.status == Status.SUCCESS) {
                    val count = state.meals.data.orEmpty().size
                    Text(
                        text = if (count == 1) "1 meal" else "$count meals",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = AppColors.Ink500,
                    )
                }
            }
        }

        // Meals Grid / Loading Skeletons / Empty State / Error State
        when (state.meals.status) {
            Status.INIT, Status.LOADING -> {
                items(
                    count = 6,
                    key = { "meal_skeleton_$it" },
                ) { index ->
                    MealCardSkeleton(
                        modifier = Modifier.padding(
                            start = if (index % 2 == 0) 20.dp else 0.dp,
                            end = if (index % 2 == 1) 20.dp else 0.dp,
                        ),
                    )
                }
            }

            Status.SUCCESS -> {
                val meals = state.meals.data.orEmpty()
                if (meals.isEmpty()) {
                    item(
                        key = "meals_empty_state",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        StateBlock(
                            icon = Res.drawable.ic_state_search_empty,
                            title = "No dishes in this category",
                            description = "Try choosing another category above to explore more Route recipes.",
                            isError = false,
                        )
                    }
                } else {
                    itemsIndexed(
                        items = meals,
                        key = { _, meal -> meal.id },
                    ) { index, meal ->
                        MealCard(
                            meal = meal,
                            isFavorite = meal.id in state.favoriteMealIds,
                            onMealClick = {
                                onCardClick(meal.id)
                            },
                            onFavoriteClick = {
                                viewModel.doAction(HomeEvents.ToggleFavorite(meal))
                            },
                            modifier = Modifier.padding(
                                start = if (index % 2 == 0) 20.dp else 0.dp,
                                end = if (index % 2 == 1) 20.dp else 0.dp,
                            ),
                        )
                    }
                }
            }

            Status.FAIL -> {
                item(
                    key = "meals_error_state",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    StateBlock(
                        icon = Res.drawable.ic_state_network_error,
                        title = "Couldn’t reach the kitchen",
                        description = "TheMealDB didn’t respond. Check your connection and try again.",
                        isError = true,
                        actionLabel = "Try again",
                        onActionClick = { viewModel.doAction(HomeEvents.Retry) },
                    )
                }
            }
        }
    }
}
