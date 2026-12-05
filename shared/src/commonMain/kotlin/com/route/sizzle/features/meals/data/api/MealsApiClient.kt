package com.route.sizzle.features.meals.data.api

import com.route.sizzle.features.meals.data.models.CategoriesResponse
import com.route.sizzle.features.meals.data.models.MealsResponse

interface MealsApiClient {
    suspend fun getCategories(): CategoriesResponse
    suspend fun getMealsByCategory(category: String): MealsResponse
    suspend fun getMealDetailsById(id: String): MealsResponse
}