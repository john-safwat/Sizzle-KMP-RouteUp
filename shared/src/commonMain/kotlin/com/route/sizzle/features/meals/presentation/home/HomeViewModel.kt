package com.route.sizzle.features.meals.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.route.sizzle.core.network.Resources
import com.route.sizzle.core.network.Results
import com.route.sizzle.core.network.Status
import com.route.sizzle.features.meals.domain.entities.Category
import com.route.sizzle.features.meals.domain.entities.Meal
import com.route.sizzle.features.meals.domain.use_cases.GetCategoriesUseCase
import com.route.sizzle.features.meals.domain.use_cases.GetMealsByCategoryUseCase
import com.route.sizzle.features.meals.domain.use_cases.ObserveFavoriteMealsUseCase
import com.route.sizzle.features.meals.domain.use_cases.ToggleFavoriteMealUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val getMealsByCategoryUseCase: GetMealsByCategoryUseCase,
    private val observeFavoriteMealsUseCase: ObserveFavoriteMealsUseCase,
    private val toggleFavoriteMealUseCase: ToggleFavoriteMealUseCase,
) : ViewModel() {

    private val state = MutableStateFlow(HomeState())
    val stateFlow = state.asStateFlow()

    private var categoriesJob: Job? = null
    private var mealsJob: Job? = null

    init {
        viewModelScope.launch(Dispatchers.IO) {
            observeFavoriteMealsUseCase().collect { favorites ->
                state.update {
                    it.copy(
                        favoriteMeals = favorites,
                        favoriteMealIds = favorites.map { meal -> meal.id }.toSet(),
                    )
                }
            }
        }
    }

    fun doAction(
        event: HomeEvents,
    ) {
        when (event) {
            is HomeEvents.ChangeIndex -> changeIndex(event)
            HomeEvents.LoadCategories -> loadCategories()
            HomeEvents.LoadMeals -> loadMeals()
            is HomeEvents.SelectCategory -> selectCategory(event.categoryName)
            is HomeEvents.ToggleFavorite -> toggleFavorite(event.meal)
            HomeEvents.Retry -> retry()
        }
    }

    private fun loadCategories(force: Boolean = false) {
        if (!force && state.value.categories.status != Status.INIT && state.value.categories.status != Status.FAIL) {
            return
        }
        categoriesJob?.cancel()
        state.update { it.copy(categories = Resources.Loading()) }
        categoriesJob = viewModelScope.launch(Dispatchers.IO) {
            when (val response = getCategoriesUseCase.getCategories()) {
                is Results.Fail<List<Category>> -> {
                    state.update {
                        it.copy(categories = Resources.Fail(response.error))
                    }
                }

                is Results.Success<List<Category>> -> {
                    state.update {
                        it.copy(categories = Resources.Success(response.data.orEmpty()))
                    }
                }
            }
        }
    }

    private fun loadMeals(force: Boolean = false) {
        if (!force && state.value.meals.status != Status.INIT && state.value.meals.status != Status.FAIL) {
            return
        }
        fetchMealsFor(state.value.selectedCategory ?: DEFAULT_CATEGORY)
    }

    private fun selectCategory(categoryName: String) {
        val nextCategory = if (state.value.selectedCategory == categoryName) null else categoryName
        state.update { it.copy(selectedCategory = nextCategory) }
        fetchMealsFor(nextCategory ?: DEFAULT_CATEGORY)
    }

    private fun retry() {
        if (state.value.categories.status == Status.FAIL || state.value.categories.status == Status.INIT) {
            loadCategories(force = true)
        }
        fetchMealsFor(state.value.selectedCategory ?: DEFAULT_CATEGORY)
    }

    private fun fetchMealsFor(category: String) {
        mealsJob?.cancel()
        state.update { it.copy(meals = Resources.Loading()) }
        mealsJob = viewModelScope.launch(Dispatchers.IO) {
            when (val response = getMealsByCategoryUseCase.getMealsByCategory(category)) {
                is Results.Fail<List<Meal>> -> {
                    state.update {
                        it.copy(meals = Resources.Fail(response.error))
                    }
                }

                is Results.Success<List<Meal>> -> {
                    state.update {
                        it.copy(meals = Resources.Success(response.data.orEmpty()))
                    }
                }
            }
        }
    }

    private fun toggleFavorite(meal: Meal) {
        val isCurrentlyFavorite = meal.id in state.value.favoriteMealIds
        viewModelScope.launch(Dispatchers.IO) {
            toggleFavoriteMealUseCase(meal, isCurrentlyFavorite)
        }
    }

    private fun changeIndex(event: HomeEvents.ChangeIndex) {
        state.update {
            it.copy(index = event.index)
        }
    }

    companion object {
        const val DEFAULT_CATEGORY = "Chicken"
    }
}
