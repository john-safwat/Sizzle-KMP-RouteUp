package com.route.sizzle.features.meals.domain.use_cases

import com.route.sizzle.features.meals.domain.repo.MealsRepo

class GetMealDetailsUseCase(val repo: MealsRepo) {

    suspend fun getMealDetails(id:String)=repo.getMealDetails(id)
}