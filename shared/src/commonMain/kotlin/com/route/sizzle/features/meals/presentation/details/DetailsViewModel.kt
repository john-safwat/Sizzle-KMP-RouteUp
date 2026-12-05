package com.route.sizzle.features.meals.presentation.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.route.sizzle.core.network.Resources
import com.route.sizzle.core.network.Results
import com.route.sizzle.core.network.Status
import com.route.sizzle.features.meals.domain.entities.Meal
import com.route.sizzle.features.meals.domain.use_cases.GetMealDetailsUseCase
import com.route.sizzle.features.meals.domain.use_cases.ObserveIsFavoriteUseCase
import com.route.sizzle.features.meals.domain.use_cases.ToggleFavoriteMealUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailsViewModel(
    private val getMealDetailsUseCase: GetMealDetailsUseCase,
    private val observeIsFavoriteUseCase: ObserveIsFavoriteUseCase,
    private val toggleFavoriteMealUseCase: ToggleFavoriteMealUseCase,
) : ViewModel() {

    private val state = MutableStateFlow(DetailsState())
    val stateFlow = state.asStateFlow()

    private var currentMealId: String? = null
    private var detailsJob: Job? = null
    private var favoriteJob: Job? = null
    private var toastCounter: Long = 0L

    fun doAction(event: DetailsEvents) {
        when (event) {
            is DetailsEvents.GetMealById -> loadMealDetails(event.id, force = false)
            DetailsEvents.Retry -> currentMealId?.let { loadMealDetails(it, force = true) }
            DetailsEvents.ToggleFavorite -> toggleFavorite()
            DetailsEvents.DismissToast -> state.update { it.copy(toast = null) }
        }
    }

    private fun observeFavorite(id: String) {
        favoriteJob?.cancel()
        favoriteJob = viewModelScope.launch(Dispatchers.IO) {
            observeIsFavoriteUseCase(id).collect { isFavorite ->
                state.update { it.copy(isFavorite = isFavorite) }
            }
        }
    }

    private fun loadMealDetails(id: String, force: Boolean) {
        if (currentMealId != id || favoriteJob == null) {
            observeFavorite(id)
        }
        val currentStatus = state.value.mealDetails.status
        if (!force && currentMealId == id && (currentStatus == Status.LOADING || currentStatus == Status.SUCCESS)) {
            return
        }
        currentMealId = id
        detailsJob?.cancel()
        state.update { it.copy(mealDetails = Resources.Loading()) }
        detailsJob = viewModelScope.launch(Dispatchers.IO) {
            when (val response = getMealDetailsUseCase.getMealDetails(id)) {
                is Results.Fail<Meal> -> {
                    state.update {
                        it.copy(mealDetails = Resources.Fail(response.error))
                    }
                }

                is Results.Success<Meal> -> {
                    val meal = response.data
                    state.update {
                        if (meal != null) {
                            it.copy(mealDetails = Resources.Success(meal))
                        } else {
                            it.copy(mealDetails = Resources.Fail(NoSuchElementException("Meal not found")))
                        }
                    }
                }
            }
        }
    }

    private fun toggleFavorite() {
        val meal = state.value.mealDetails.data ?: return
        val isCurrentlyFavorite = state.value.isFavorite
        val nextFavorite = !isCurrentlyFavorite
        toastCounter += 1
        state.update { current ->
            current.copy(
                isFavorite = nextFavorite,
                toast = DetailToast(
                    id = toastCounter,
                    message = if (nextFavorite) "Saved to cookbook" else "Removed from saved",
                    type = if (nextFavorite) DetailToastType.SAVED else DetailToastType.REMOVED,
                ),
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            toggleFavoriteMealUseCase(meal, isCurrentlyFavorite)
        }
    }
}
