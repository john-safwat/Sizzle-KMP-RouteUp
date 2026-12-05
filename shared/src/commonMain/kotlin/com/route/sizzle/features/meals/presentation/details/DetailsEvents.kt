package com.route.sizzle.features.meals.presentation.details

sealed interface DetailsEvents {
    data class GetMealById(val id: String) : DetailsEvents
    data object Retry : DetailsEvents
    data object ToggleFavorite : DetailsEvents
    data object DismissToast : DetailsEvents
}
