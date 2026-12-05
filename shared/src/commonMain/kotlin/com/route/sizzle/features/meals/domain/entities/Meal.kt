package com.route.sizzle.features.meals.domain.entities

data class Meal(
    val id: String,
    val name: String,
    val image: String,
    val area: String? = null,
    val category: String? = null,
    val instructions: String? = null,
    val tags: List<String> = emptyList(),
    val youtubeUrl: String? = null,
    val ingredients: List<Ingredient> = emptyList(),
) {
    val subtitle: String
        get() = area?.takeIf { it.isNotBlank() }
            ?: category?.takeIf { it.isNotBlank() }
            ?: "Tap for recipe"

    val areaBadgeLabel: String?
        get() = area?.trim()?.takeIf { it.isNotEmpty() }?.let { "$it cuisine" }

    val displayTags: List<String>
        get() {
            val excluded = buildSet {
                category?.trim()?.lowercase()?.let(::add)
                area?.trim()?.lowercase()?.let(::add)
            }
            return tags
                .map { it.trim() }
                .filter { it.isNotEmpty() && it.lowercase() !in excluded }
                .distinctBy { it.lowercase() }
                .take(MAX_FREE_TAGS)
        }

    companion object {
        const val MAX_FREE_TAGS = 3
    }
}


data class Ingredient(
    val name: String,
    val measure: String? = null,
) {
    val displayName: String
        get() {
            val trimmed = name.trim()
            if (trimmed.isEmpty()) return ""
            return if (trimmed.none { it.isUpperCase() }) {
                trimmed.split(WHITESPACE_REGEX).joinToString(" ") { word ->
                    word.replaceFirstChar { it.titlecase() }
                }
            } else {
                trimmed
            }
        }

    val imageUrl: String
        get() {
            val slug = name.trim()
                .lowercase()
                .replace(WHITESPACE_REGEX, "_")
            return "https://www.themealdb.com/images/ingredients/$slug-small.png"
        }

    private companion object {
        val WHITESPACE_REGEX = Regex("\\s+")
    }
}