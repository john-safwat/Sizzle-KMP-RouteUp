package com.route.sizzle.features.meals.domain.repo

import com.route.sizzle.core.network.Results
import com.route.sizzle.features.meals.domain.entities.Category
import com.route.sizzle.features.meals.domain.entities.Meal
import kotlinx.coroutines.flow.Flow

interface MealsRepo {

    suspend fun getCategories(): Results<List<Category>>
    suspend fun getMealsByCategory(category: String): Results<List<Meal>>
    suspend fun getMealDetails(id: String): Results<Meal>

    fun observeFavoriteMeals(): Flow<List<Meal>>
    fun observeIsFavorite(id: String): Flow<Boolean>
    suspend fun addFavorite(meal: Meal)
    suspend fun removeFavorite(id: String)
}