package com.route.sizzle.features.meals.presentation.details

import com.route.sizzle.core.network.Resources
import com.route.sizzle.features.meals.domain.entities.Meal

enum class DetailToastType {
    SAVED,
    REMOVED,
}

data class DetailToast(
    val id: Long,
    val message: String,
    val type: DetailToastType,
)

data class DetailsState(
    val mealDetails: Resources<Meal> = Resources.Init(),
    val isFavorite: Boolean = false,
    val toast: DetailToast? = null,
)
