package com.route.sizzle.features.meals.domain.use_cases

import com.route.sizzle.features.meals.domain.repo.MealsRepo

class GetCategoriesUseCase(val repo: MealsRepo) {
    suspend fun getCategories() = repo.getCategories()
}