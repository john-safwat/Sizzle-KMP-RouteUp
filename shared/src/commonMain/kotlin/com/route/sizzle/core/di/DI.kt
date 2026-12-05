package com.route.sizzle.core.di

import com.route.sizzle.core.databae.AppDatabase
import com.route.sizzle.core.network.ApiClientFactory
import com.route.sizzle.features.meals.data.api.MealsApiClient
import com.route.sizzle.features.meals.data.api.MealsApiClientImpl
import com.route.sizzle.features.meals.data.repo.MealsRepoImpl
import com.route.sizzle.features.meals.domain.repo.MealsRepo
import com.route.sizzle.features.meals.domain.use_cases.GetCategoriesUseCase
import com.route.sizzle.features.meals.domain.use_cases.GetMealDetailsUseCase
import com.route.sizzle.features.meals.domain.use_cases.GetMealsByCategoryUseCase
import com.route.sizzle.features.meals.domain.use_cases.ObserveFavoriteMealsUseCase
import com.route.sizzle.features.meals.domain.use_cases.ObserveIsFavoriteUseCase
import com.route.sizzle.features.meals.domain.use_cases.ToggleFavoriteMealUseCase
import com.route.sizzle.features.meals.presentation.details.DetailsViewModel
import com.route.sizzle.features.meals.presentation.home.HomeViewModel
import io.ktor.client.HttpClient
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.bind
import org.koin.dsl.module


expect val platformModule: Module

val dataModule = module {
    single<HttpClient> { ApiClientFactory.client }
    singleOf(::MealsApiClientImpl).bind<MealsApiClient>()
    single { get<AppDatabase>().createMealDao() }
}

val domainModule = module {
    factoryOf(::MealsRepoImpl).bind<MealsRepo>()
    factoryOf(::GetCategoriesUseCase)
    factoryOf(::GetMealsByCategoryUseCase)
    factoryOf(::GetMealDetailsUseCase)
    factoryOf(::ObserveFavoriteMealsUseCase)
    factoryOf(::ObserveIsFavoriteUseCase)
    factoryOf(::ToggleFavoriteMealUseCase)
}

val presentationModule = module {
    factoryOf(::HomeViewModel)
    factoryOf(::DetailsViewModel)
}

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(platformModule, dataModule, domainModule, presentationModule)
    }
}