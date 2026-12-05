package com.route.sizzle.features.meals.data.mapper

import com.route.sizzle.features.meals.data.models.CategoriesResponse
import com.route.sizzle.features.meals.data.models.CategoryResponse
import com.route.sizzle.features.meals.data.models.MealLocalModel
import com.route.sizzle.features.meals.data.models.MealResponse
import com.route.sizzle.features.meals.data.models.MealsResponse
import com.route.sizzle.features.meals.domain.entities.Category
import com.route.sizzle.features.meals.domain.entities.Ingredient
import com.route.sizzle.features.meals.domain.entities.Meal

fun CategoriesResponse.mapToDomain(): List<Category> =
    this.categories.map { category -> category.toDomain() }

fun CategoryResponse.toDomain(): Category =
    Category(idCategory, strCategory, strCategoryThumb)

fun MealsResponse.mapToDomain(fallbackCategory: String? = null): List<Meal> =
    this.meals?.map { meal -> meal.toDomain(fallbackCategory) }.orEmpty()

fun MealResponse.toDomain(fallbackCategory: String? = null): Meal = Meal(
    id = idMeal,
    name = strMeal,
    image = strMealThumb.orEmpty(),
    area = strArea?.trim()?.takeIf { it.isNotEmpty() },
    category = strCategory?.trim()?.takeIf { it.isNotEmpty() } ?: fallbackCategory,
    instructions = strInstructions?.normalizeInstructions(),
    tags = strTags?.toTagList().orEmpty(),
    youtubeUrl = strYoutube?.trim()?.takeIf { it.isNotEmpty() },
    ingredients = toIngredients(),
)

fun Meal.toLocalModel(): MealLocalModel = MealLocalModel(
    id = id,
    name = name,
    strMealThumb = image,
    area = area?.takeIf { it.isNotBlank() } ?: category.orEmpty(),
)

fun MealLocalModel.toDomain(): Meal = Meal(
    id = id,
    name = name,
    image = strMealThumb,
    area = area.takeIf { it.isNotBlank() },
)

private val EXCESS_NEWLINES_REGEX = Regex("\n{3,}")

private fun String.normalizeInstructions(): String? =
    replace("\r\n", "\n")
        .replace('\r', '\n')
        .replace(EXCESS_NEWLINES_REGEX, "\n\n")
        .trim()
        .takeIf { it.isNotEmpty() }

private fun String.toTagList(): List<String> =
    split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinctBy { it.lowercase() }

private fun MealResponse.toIngredients(): List<Ingredient> =
    listOf(
        strIngredient1 to strMeasure1,
        strIngredient2 to strMeasure2,
        strIngredient3 to strMeasure3,
        strIngredient4 to strMeasure4,
        strIngredient5 to strMeasure5,
        strIngredient6 to strMeasure6,
        strIngredient7 to strMeasure7,
        strIngredient8 to strMeasure8,
        strIngredient9 to strMeasure9,
        strIngredient10 to strMeasure10,
        strIngredient11 to strMeasure11,
        strIngredient12 to strMeasure12,
        strIngredient13 to strMeasure13,
        strIngredient14 to strMeasure14,
        strIngredient15 to strMeasure15,
        strIngredient16 to strMeasure16,
        strIngredient17 to strMeasure17,
        strIngredient18 to strMeasure18,
        strIngredient19 to strMeasure19,
        strIngredient20 to strMeasure20,
    ).mapNotNull { (name, measure) ->
        val cleanName = name?.trim()
        if (cleanName.isNullOrEmpty()) null
        else Ingredient(
            name = cleanName,
            measure = measure?.trim()?.takeIf { it.isNotEmpty() },
        )
    }