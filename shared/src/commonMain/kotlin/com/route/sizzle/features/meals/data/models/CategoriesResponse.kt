package com.route.sizzle.features.meals.data.models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CategoriesResponse(
    @SerialName("categories")
    val categories: List<CategoryResponse>
)