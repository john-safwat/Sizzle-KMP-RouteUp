package com.route.sizzle.features.meals.domain.entities

import kotlinx.serialization.SerialName

data class Category(
    val id: String,
    val name: String,
    val image: String
)
