package com.route.sizzle.features.meals.presentation.home.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.route.sizzle.core.theme.AppColors
import com.route.sizzle.features.meals.presentation.composables.MealCard
import com.route.sizzle.features.meals.presentation.composables.StateBlock
import com.route.sizzle.features.meals.presentation.home.HomeEvents
import com.route.sizzle.features.meals.presentation.home.HomeViewModel
import sizzle.shared.generated.resources.Res
import sizzle.shared.generated.resources.ic_state_saved_empty

@Composable
fun SavedTab(
    viewModel: HomeViewModel,
    onCardClick: (String) -> Unit,
) {
    val state by viewModel.stateFlow.collectAsState()
    val favorites = state.favoriteMeals

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Mist),
        contentPadding = PaddingValues(top = 18.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(
            key = "saved_section_header",
            span = { GridItemSpan(maxLineSpan) },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = "Saved recipes",
                    style = MaterialTheme.typography.titleLarge,
                    color = AppColors.Ink900,
                )

                if (favorites.isNotEmpty()) {
                    val count = favorites.size
                    Text(
                        text = if (count == 1) "1 recipe" else "$count recipes",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = AppColors.Ink500,
                    )
                }
            }
        }

        if (favorites.isEmpty()) {
            item(
                key = "saved_empty_state",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                StateBlock(
                    icon = Res.drawable.ic_state_saved_empty,
                    title = "No saved recipes yet",
                    description = "Tap the heart on any dish to keep it in your Route cookbook.",
                    isError = false,
                    actionLabel = "Explore recipes",
                    onActionClick = {
                        viewModel.doAction(HomeEvents.ChangeIndex(0))
                    },
                )
            }
        } else {
            itemsIndexed(
                items = favorites,
                key = { _, meal -> meal.id },
            ) { index, meal ->
                MealCard(
                    meal = meal,
                    isFavorite = true,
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
}
