package com.route.sizzle.features.meals.domain.use_cases

import com.route.sizzle.features.meals.domain.entities.Meal
import com.route.sizzle.features.meals.domain.repo.MealsRepo

class ToggleFavoriteMealUseCase(private val repo: MealsRepo) {
    suspend operator fun invoke(meal: Meal, isCurrentlyFavorite: Boolean) {
        if (isCurrentlyFavorite) {
            repo.removeFavorite(meal.id)
        } else {
            repo.addFavorite(meal)
        }
    }
}
