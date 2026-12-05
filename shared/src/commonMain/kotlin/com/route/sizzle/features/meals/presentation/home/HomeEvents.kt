package com.route.sizzle.features.meals.presentation.home

import com.route.sizzle.features.meals.domain.entities.Meal

sealed interface HomeEvents {
    data class ChangeIndex(val index: Int) : HomeEvents
    data object LoadCategories : HomeEvents
    data object LoadMeals : HomeEvents
    data class SelectCategory(val categoryName: String) : HomeEvents
    data class ToggleFavorite(val meal: Meal) : HomeEvents
    data object Retry : HomeEvents
}
