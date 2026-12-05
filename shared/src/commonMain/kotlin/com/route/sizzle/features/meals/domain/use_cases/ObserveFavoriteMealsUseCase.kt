package com.route.sizzle.features.meals.domain.use_cases

import com.route.sizzle.features.meals.domain.entities.Meal
import com.route.sizzle.features.meals.domain.repo.MealsRepo
import kotlinx.coroutines.flow.Flow

class ObserveFavoriteMealsUseCase(private val repo: MealsRepo) {
    operator fun invoke(): Flow<List<Meal>> = repo.observeFavoriteMeals()
}
