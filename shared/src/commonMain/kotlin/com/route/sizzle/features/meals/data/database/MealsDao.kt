package com.route.sizzle.features.meals.data.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.route.sizzle.features.meals.data.models.MealLocalModel
import kotlinx.coroutines.flow.Flow

@Dao
interface MealsDao {

    @Query("SELECT * FROM Meals")
    suspend fun getAllMeals(): List<MealLocalModel>

    @Query("SELECT * FROM Meals")
    fun observeAllMeals(): Flow<List<MealLocalModel>>

    @Query("SELECT EXISTS(SELECT 1 FROM Meals WHERE id = :id)")
    fun observeIsFavorite(id: String): Flow<Boolean>

    @Upsert
    suspend fun addMeal(meal: MealLocalModel)

    @Query("DELETE FROM Meals WHERE id = :id")
    suspend fun removeMeal(id: String)
}