package com.route.sizzle.features.meals.domain.use_cases

import com.route.sizzle.features.meals.domain.repo.MealsRepo

class GetMealsByCategoryUseCase(val repo: MealsRepo) {
    suspend fun getMealsByCategory(category: String) = repo.getMealsByCategory(category)
}
