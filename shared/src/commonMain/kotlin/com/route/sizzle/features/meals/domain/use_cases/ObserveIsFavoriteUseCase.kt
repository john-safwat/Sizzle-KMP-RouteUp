package com.route.sizzle.features.meals.domain.use_cases

import com.route.sizzle.features.meals.domain.repo.MealsRepo
import kotlinx.coroutines.flow.Flow

class ObserveIsFavoriteUseCase(private val repo: MealsRepo) {
    operator fun invoke(id: String): Flow<Boolean> = repo.observeIsFavorite(id)
}
