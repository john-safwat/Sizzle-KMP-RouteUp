package com.route.sizzle.features.meals.data.api

import com.route.sizzle.features.meals.data.models.CategoriesResponse
import com.route.sizzle.features.meals.data.models.MealsResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class MealsApiClientImpl(val client: HttpClient) : MealsApiClient {
    override suspend fun getCategories(): CategoriesResponse {
        return client.get("categories.php").body()
    }

    override suspend fun getMealsByCategory(category: String): MealsResponse {
        return client.get("filter.php") {
            parameter("c", category)
        }.body()
    }

    override suspend fun getMealDetailsById(id: String): MealsResponse {
        return  client.get("lookup.php"){
            parameter("i" ,id)
        }.body()
    }
}