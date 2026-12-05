package com.route.sizzle.features.meals.data.models


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CategoryResponse(
    @SerialName("idCategory")
    val idCategory: String,
    @SerialName("strCategory")
    val strCategory: String,
    @SerialName("strCategoryDescription")
    val strCategoryDescription: String,
    @SerialName("strCategoryThumb")
    val strCategoryThumb: String
)