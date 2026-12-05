package com.route.sizzle

import com.route.sizzle.core.network.Resources
import com.route.sizzle.core.network.Results
import com.route.sizzle.core.network.Status
import com.route.sizzle.features.meals.data.api.MealsApiClient
import com.route.sizzle.features.meals.data.database.MealsDao
import com.route.sizzle.features.meals.data.mapper.mapToDomain
import com.route.sizzle.features.meals.data.mapper.toDomain
import com.route.sizzle.features.meals.data.models.CategoriesResponse
import com.route.sizzle.features.meals.data.models.CategoryResponse
import com.route.sizzle.features.meals.data.models.MealLocalModel
import com.route.sizzle.features.meals.data.models.MealResponse
import com.route.sizzle.features.meals.data.models.MealsResponse
import com.route.sizzle.features.meals.data.repo.MealsRepoImpl
import com.route.sizzle.features.meals.domain.use_cases.GetCategoriesUseCase
import com.route.sizzle.features.meals.domain.use_cases.GetMealDetailsUseCase
import com.route.sizzle.features.meals.domain.use_cases.GetMealsByCategoryUseCase
import com.route.sizzle.features.meals.domain.use_cases.ObserveFavoriteMealsUseCase
import com.route.sizzle.features.meals.domain.use_cases.ObserveIsFavoriteUseCase
import com.route.sizzle.features.meals.domain.use_cases.ToggleFavoriteMealUseCase
import com.route.sizzle.features.meals.presentation.details.DetailToastType
import com.route.sizzle.features.meals.presentation.details.DetailsEvents
import com.route.sizzle.features.meals.presentation.details.DetailsViewModel
import com.route.sizzle.features.meals.presentation.home.HomeEvents
import com.route.sizzle.features.meals.presentation.home.HomeViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MealsFeatureTest {

    @Test
    fun resourcesFailHasFailStatus() {
        val resource = Resources.Fail<String>(RuntimeException("boom"))
        assertEquals(Status.FAIL, resource.status)
    }

    @Test
    fun mealMapperSubtitleFallbackOrder() {
        val withArea = MealResponse(
            idMeal = "1",
            strMeal = "Teriyaki Chicken",
            strMealThumb = "https://example.com/1.jpg",
            strArea = "Japanese",
            strCategory = "Chicken",
        ).toDomain(fallbackCategory = "Fallback")
        assertEquals("Japanese", withArea.subtitle)

        val withCategory = MealResponse(
            idMeal = "2",
            strMeal = "Fish Pie",
            strMealThumb = null,
            strArea = null,
            strCategory = "Seafood",
        ).toDomain(fallbackCategory = "Fallback")
        assertEquals("Seafood", withCategory.subtitle)
        assertEquals("", withCategory.image)

        val withFallbackCategory = MealResponse(
            idMeal = "3",
            strMeal = "Garides Saganaki",
            strMealThumb = "https://example.com/3.jpg",
        ).toDomain(fallbackCategory = "Seafood")
        assertEquals("Seafood", withFallbackCategory.subtitle)

        val noMetadata = MealResponse(
            idMeal = "4",
            strMeal = "Kafteji",
        ).toDomain()
        assertEquals("Tap for recipe", noMetadata.subtitle)
    }

    @Test
    fun mealsResponseNullMapsToEmptyList() {
        val response = MealsResponse(meals = null)
        assertTrue(response.mapToDomain("Goat").isEmpty())
    }

    @Test
    fun repoReturnsSuccessAndFail() = runBlocking<Unit> {
        val api = FakeMealsApiClient()
        val repo = MealsRepoImpl(api, FakeMealsDao())

        val success = repo.getMealsByCategory("Seafood")
        assertIs<Results.Success<*>>(success)
        assertEquals(1, (success as Results.Success).data?.size)
        assertEquals("Fish Pie", success.data?.first()?.name)

        api.shouldFailMeals = true
        val failure = repo.getMealsByCategory("Seafood")
        assertIs<Results.Fail<*>>(failure)
    }

    @Test
    fun homeViewModelLoadsDefaultFeedFiltersAndDeselects() = runBlocking<Unit> {
        val api = FakeMealsApiClient()
        val repo = MealsRepoImpl(api, FakeMealsDao())
        val vm = HomeViewModel(
            getCategoriesUseCase = GetCategoriesUseCase(repo),
            getMealsByCategoryUseCase = GetMealsByCategoryUseCase(repo),
            observeFavoriteMealsUseCase = ObserveFavoriteMealsUseCase(repo),
            toggleFavoriteMealUseCase = ToggleFavoriteMealUseCase(repo),
        )

        vm.doAction(HomeEvents.LoadCategories)
        vm.doAction(HomeEvents.LoadMeals)
        awaitCondition {
            vm.stateFlow.value.categories.status == Status.SUCCESS &&
                vm.stateFlow.value.meals.status == Status.SUCCESS
        }

        assertNull(vm.stateFlow.value.selectedCategory)
        assertEquals("Popular picks", vm.stateFlow.value.mealsSectionTitle)
        assertEquals(HomeViewModel.DEFAULT_CATEGORY, api.requestedCategories.last())
        assertEquals("Teriyaki Chicken Casserole", vm.stateFlow.value.meals.data?.first()?.name)

        // Select Seafood category
        vm.doAction(HomeEvents.SelectCategory("Seafood"))
        awaitCondition {
            vm.stateFlow.value.selectedCategory == "Seafood" &&
                vm.stateFlow.value.meals.status == Status.SUCCESS &&
                vm.stateFlow.value.meals.data?.firstOrNull()?.name == "Fish Pie"
        }
        assertEquals("Seafood", vm.stateFlow.value.mealsSectionTitle)

        // Tap Seafood again -> deselects back to Popular picks (Chicken)
        vm.doAction(HomeEvents.SelectCategory("Seafood"))
        awaitCondition {
            vm.stateFlow.value.selectedCategory == null &&
                vm.stateFlow.value.meals.status == Status.SUCCESS &&
                vm.stateFlow.value.meals.data?.firstOrNull()?.name == "Teriyaki Chicken Casserole"
        }
        assertEquals("Popular picks", vm.stateFlow.value.mealsSectionTitle)
    }

    @Test
    fun homeViewModelRetryRecoversFromFailure() = runBlocking<Unit> {
        val api = FakeMealsApiClient(shouldFailCategories = true, shouldFailMeals = true)
        val repo = MealsRepoImpl(api, FakeMealsDao())
        val vm = HomeViewModel(
            getCategoriesUseCase = GetCategoriesUseCase(repo),
            getMealsByCategoryUseCase = GetMealsByCategoryUseCase(repo),
            observeFavoriteMealsUseCase = ObserveFavoriteMealsUseCase(repo),
            toggleFavoriteMealUseCase = ToggleFavoriteMealUseCase(repo),
        )

        vm.doAction(HomeEvents.LoadCategories)
        vm.doAction(HomeEvents.LoadMeals)
        awaitCondition {
            vm.stateFlow.value.categories.status == Status.FAIL &&
                vm.stateFlow.value.meals.status == Status.FAIL
        }

        api.shouldFailCategories = false
        api.shouldFailMeals = false
        vm.doAction(HomeEvents.Retry)
        awaitCondition {
            vm.stateFlow.value.categories.status == Status.SUCCESS &&
                vm.stateFlow.value.meals.status == Status.SUCCESS
        }

        assertEquals(2, vm.stateFlow.value.categories.data?.size)
        assertEquals(1, vm.stateFlow.value.meals.data?.size)
    }

    @Test
    fun mealDetailsMapperParsesInstructionsTagsYoutubeAndIngredients() {
        val meal = MealResponse(
            idMeal = "52772",
            strMeal = "Teriyaki Chicken Casserole",
            strMealThumb = "https://www.themealdb.com/images/media/meals/wvpsxx1468256321.jpg",
            strArea = "Japanese",
            strCategory = "Chicken",
            strInstructions = "Preheat oven.\r\n\r\n\r\nCombine soy sauce & water.  ",
            strTags = "Chicken, Meat, Casserole, Quick, ExtraTag, meat",
            strYoutube = "https://www.youtube.com/watch?v=4aZr5hZXP_s",
            strIngredient1 = "soy sauce",
            strMeasure1 = "3/4 cup",
            strIngredient2 = "Stir-fry Vegetables",
            strMeasure2 = "1 (12 oz.) bag",
            strIngredient3 = "   ",
            strMeasure3 = "ignored",
        ).toDomain()

        assertEquals("Preheat oven.\n\nCombine soy sauce & water.", meal.instructions)
        assertEquals("Japanese cuisine", meal.areaBadgeLabel)
        // Category duplicate removed, case-insensitive duplicate removed, capped at 3 free tags
        assertEquals(listOf("Meat", "Casserole", "Quick"), meal.displayTags)
        assertEquals("https://www.youtube.com/watch?v=4aZr5hZXP_s", meal.youtubeUrl)
        assertEquals(2, meal.ingredients.size)
        assertEquals("Soy Sauce", meal.ingredients[0].displayName)
        assertEquals("https://www.themealdb.com/images/ingredients/soy_sauce-small.png", meal.ingredients[0].imageUrl)
        assertEquals("3/4 cup", meal.ingredients[0].measure)
        assertEquals("Stir-fry Vegetables", meal.ingredients[1].displayName)
        assertEquals("https://www.themealdb.com/images/ingredients/stir-fry_vegetables-small.png", meal.ingredients[1].imageUrl)
    }

    @Test
    fun repoGetMealDetailsHandlesMissingMealAsFail() = runBlocking<Unit> {
        val api = FakeMealsApiClient(returnNullMealDetails = true)
        val repo = MealsRepoImpl(api, FakeMealsDao())

        val result = repo.getMealDetails("99999")
        assertIs<Results.Fail<*>>(result)
    }

    @Test
    fun detailsViewModelLoadsRetriesAndTogglesFavorite() = runBlocking<Unit> {
        val api = FakeMealsApiClient(shouldFailDetails = true)
        val dao = FakeMealsDao()
        val repo = MealsRepoImpl(api, dao)
        val vm = DetailsViewModel(
            getMealDetailsUseCase = GetMealDetailsUseCase(repo),
            observeIsFavoriteUseCase = ObserveIsFavoriteUseCase(repo),
            toggleFavoriteMealUseCase = ToggleFavoriteMealUseCase(repo),
        )

        vm.doAction(DetailsEvents.GetMealById("52772"))
        awaitCondition { vm.stateFlow.value.mealDetails.status == Status.FAIL }

        api.shouldFailDetails = false
        vm.doAction(DetailsEvents.Retry)
        awaitCondition { vm.stateFlow.value.mealDetails.status == Status.SUCCESS }

        val meal = vm.stateFlow.value.mealDetails.data
        assertEquals("Teriyaki Chicken Casserole", meal?.name)
        assertEquals(2, meal?.ingredients?.size)

        // Toggle favorite ON -> persisted in DAO
        vm.doAction(DetailsEvents.ToggleFavorite)
        awaitCondition { "52772" in dao.savedIds }
        assertTrue(vm.stateFlow.value.isFavorite)
        assertEquals("Saved to cookbook", vm.stateFlow.value.toast?.message)
        assertEquals(DetailToastType.SAVED, vm.stateFlow.value.toast?.type)

        // Toggle favorite OFF -> removed from DAO
        vm.doAction(DetailsEvents.ToggleFavorite)
        awaitCondition { "52772" !in dao.savedIds }
        assertFalse(vm.stateFlow.value.isFavorite)
        assertEquals("Removed from saved", vm.stateFlow.value.toast?.message)
        assertEquals(DetailToastType.REMOVED, vm.stateFlow.value.toast?.type)

        // Dismiss toast
        vm.doAction(DetailsEvents.DismissToast)
        assertNull(vm.stateFlow.value.toast)
    }

    @Test
    fun favoritesStayInSyncBetweenHomeCardAndDetailsScreen() = runBlocking<Unit> {
        val api = FakeMealsApiClient()
        val dao = FakeMealsDao()
        val repo = MealsRepoImpl(api, dao)

        val homeVm = HomeViewModel(
            getCategoriesUseCase = GetCategoriesUseCase(repo),
            getMealsByCategoryUseCase = GetMealsByCategoryUseCase(repo),
            observeFavoriteMealsUseCase = ObserveFavoriteMealsUseCase(repo),
            toggleFavoriteMealUseCase = ToggleFavoriteMealUseCase(repo),
        )
        val detailsVm = DetailsViewModel(
            getMealDetailsUseCase = GetMealDetailsUseCase(repo),
            observeIsFavoriteUseCase = ObserveIsFavoriteUseCase(repo),
            toggleFavoriteMealUseCase = ToggleFavoriteMealUseCase(repo),
        )

        homeVm.doAction(HomeEvents.LoadMeals)
        awaitCondition { homeVm.stateFlow.value.meals.status == Status.SUCCESS }
        val cardMeal = homeVm.stateFlow.value.meals.data!!.first()

        // Favorite from card on Home screen
        homeVm.doAction(HomeEvents.ToggleFavorite(cardMeal))
        awaitCondition { cardMeal.id in homeVm.stateFlow.value.favoriteMealIds }

        // Open Details screen for the same meal -> already favorited
        detailsVm.doAction(DetailsEvents.GetMealById(cardMeal.id))
        awaitCondition {
            detailsVm.stateFlow.value.mealDetails.status == Status.SUCCESS &&
                detailsVm.stateFlow.value.isFavorite
        }

        // Unfavorite from Details screen -> Home card updates automatically
        detailsVm.doAction(DetailsEvents.ToggleFavorite)
        awaitCondition { cardMeal.id !in homeVm.stateFlow.value.favoriteMealIds }
        assertFalse(detailsVm.stateFlow.value.isFavorite)
    }

    private suspend fun awaitCondition(timeoutMs: Long = 2000L, predicate: () -> Boolean) {
        val step = 10L
        var elapsed = 0L
        while (!predicate() && elapsed < timeoutMs) {
            delay(step)
            elapsed += step
        }
        assertTrue(predicate(), "Condition was not met within ${timeoutMs}ms")
    }

    private class FakeMealsDao : MealsDao {
        private val meals = MutableStateFlow<List<MealLocalModel>>(emptyList())
        val savedIds: Set<String> get() = meals.value.map { it.id }.toSet()

        override suspend fun getAllMeals(): List<MealLocalModel> = meals.value

        override fun observeAllMeals(): Flow<List<MealLocalModel>> = meals

        override fun observeIsFavorite(id: String): Flow<Boolean> =
            meals.map { list -> list.any { it.id == id } }

        override suspend fun addMeal(meal: MealLocalModel) {
            meals.update { list -> list.filterNot { it.id == meal.id } + meal }
        }

        override suspend fun removeMeal(id: String) {
            meals.update { list -> list.filterNot { it.id == id } }
        }
    }

    private class FakeMealsApiClient(
        var shouldFailCategories: Boolean = false,
        var shouldFailMeals: Boolean = false,
        var shouldFailDetails: Boolean = false,
        var returnNullMealDetails: Boolean = false,
    ) : MealsApiClient {
        val requestedCategories = mutableListOf<String>()

        override suspend fun getCategories(): CategoriesResponse {
            if (shouldFailCategories) throw RuntimeException("network error")
            return CategoriesResponse(
                categories = listOf(
                    CategoryResponse("1", "Chicken", "Chicken dishes", "https://example.com/chicken.png"),
                    CategoryResponse("2", "Seafood", "Seafood dishes", "https://example.com/seafood.png"),
                ),
            )
        }

        override suspend fun getMealsByCategory(category: String): MealsResponse {
            requestedCategories += category
            if (shouldFailMeals) throw RuntimeException("network error")
            return when (category) {
                "Seafood" -> MealsResponse(
                    meals = listOf(
                        MealResponse("201", "Fish Pie", "https://example.com/fish.jpg", "British"),
                    ),
                )

                else -> MealsResponse(
                    meals = listOf(
                        MealResponse("101", "Teriyaki Chicken Casserole", "https://example.com/chicken.jpg", "Japanese"),
                    ),
                )
            }
        }

        override suspend fun getMealDetailsById(id: String): MealsResponse {
            if (shouldFailDetails) throw RuntimeException("network error")
            if (returnNullMealDetails) return MealsResponse(meals = null)
            return MealsResponse(
                meals = listOf(
                    MealResponse(
                        idMeal = id,
                        strMeal = "Teriyaki Chicken Casserole",
                        strMealThumb = "https://example.com/chicken.jpg",
                        strArea = "Japanese",
                        strCategory = "Chicken",
                        strInstructions = "Preheat oven to 350° F.",
                        strTags = "Meat,Casserole",
                        strYoutube = "https://www.youtube.com/watch?v=4aZr5hZXP_s",
                        strIngredient1 = "Soy Sauce",
                        strMeasure1 = "3/4 cup",
                        strIngredient2 = "Water",
                        strMeasure2 = "1/2 cup",
                    ),
                ),
            )
        }
    }
}
