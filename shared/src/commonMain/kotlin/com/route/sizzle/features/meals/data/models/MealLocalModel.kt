package com.route.sizzle.features.meals.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("Meals")
data class MealLocalModel(
    @PrimaryKey val id: String,
    val name: String,
    val strMealThumb: String,
    val area: String,
)