package com.route.sizzle.features.meals.presentation.home

import com.route.sizzle.core.network.Resources
import com.route.sizzle.features.meals.domain.entities.Category
import com.route.sizzle.features.meals.domain.entities.Meal

data class HomeState(
    val index: Int = 0,
    val categories: Resources<List<Category>> = Resources.Init(),
    val meals: Resources<List<Meal>> = Resources.Init(),
    val selectedCategory: String? = null,
    val favoriteMealIds: Set<String> = emptySet(),
    val favoriteMeals: List<Meal> = emptyList(),
) {
    val mealsSectionTitle: String
        get() = selectedCategory ?: "Popular picks"
}
