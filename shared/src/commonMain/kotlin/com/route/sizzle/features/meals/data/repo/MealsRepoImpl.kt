package com.route.sizzle.features.meals.data.repo

import com.route.sizzle.core.network.Results
import com.route.sizzle.features.meals.data.api.MealsApiClient
import com.route.sizzle.features.meals.data.database.MealsDao
import com.route.sizzle.features.meals.data.mapper.mapToDomain
import com.route.sizzle.features.meals.data.mapper.toDomain
import com.route.sizzle.features.meals.data.mapper.toLocalModel
import com.route.sizzle.features.meals.domain.entities.Category
import com.route.sizzle.features.meals.domain.entities.Meal
import com.route.sizzle.features.meals.domain.repo.MealsRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.coroutines.cancellation.CancellationException

class MealsRepoImpl(
    val client: MealsApiClient,
    private val dao: MealsDao,
) : MealsRepo {
    override suspend fun getCategories(): Results<List<Category>> {
        return try {
            val response = client.getCategories()
            Results.Success(response.mapToDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Results.Fail(e)
        }
    }

    override suspend fun getMealsByCategory(category: String): Results<List<Meal>> {
        return try {
            val response = client.getMealsByCategory(category)
            Results.Success(response.mapToDomain(fallbackCategory = category))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Results.Fail(e)
        }
    }

    override suspend fun getMealDetails(id: String): Results<Meal> {
        return try {
            val response = client.getMealDetailsById(id)
            val meal = response.meals?.firstOrNull()?.toDomain()
            if (meal != null) {
                Results.Success(meal)
            } else {
                Results.Fail(NoSuchElementException("Meal not found for id=$id"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Results.Fail(e)
        }
    }

    override fun observeFavoriteMeals(): Flow<List<Meal>> =
        dao.observeAllMeals().map { meals -> meals.map { it.toDomain() } }

    override fun observeIsFavorite(id: String): Flow<Boolean> =
        dao.observeIsFavorite(id)

    override suspend fun addFavorite(meal: Meal) {
        dao.addMeal(meal.toLocalModel())
    }

    override suspend fun removeFavorite(id: String) {
        dao.removeMeal(id)
    }
}