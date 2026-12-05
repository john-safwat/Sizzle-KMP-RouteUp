package com.route.sizzle

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import com.route.sizzle.core.routes.DetailsRoute
import com.route.sizzle.core.routes.HomeRoute
import com.route.sizzle.core.theme.AppTheme
import com.route.sizzle.core.theme.AppTypo
import com.route.sizzle.features.meals.presentation.details.DetailsView
import com.route.sizzle.features.meals.presentation.home.HomeView

@Composable
@Preview
fun App() {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
                add(KtorNetworkFetcherFactory())
            }
            .crossfade(true)
            .build()
    }
    val navController = rememberNavController()

    MaterialTheme(
        colorScheme = AppTheme.SizzleColorScheme,
        shapes = AppTheme.AppShapes,
        typography = AppTypo(),
    ) {
        NavHost(navController, startDestination = HomeRoute) {
            composable<HomeRoute> {
                HomeView { id ->
                    navController.navigate(DetailsRoute(id))
                }
            }
            composable<DetailsRoute> { backstack ->
                val id = backstack.toRoute<DetailsRoute>().id
                DetailsView(id , {navController.popBackStack()})
            }
        }
    }
}
