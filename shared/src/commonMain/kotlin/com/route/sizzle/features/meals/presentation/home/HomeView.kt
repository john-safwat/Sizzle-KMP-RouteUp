package com.route.sizzle.features.meals.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.route.sizzle.core.theme.AppColors
import com.route.sizzle.features.meals.presentation.composables.HeaderCard
import com.route.sizzle.features.meals.presentation.home.tabs.HomeTab
import com.route.sizzle.features.meals.presentation.home.tabs.SavedTab
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import sizzle.shared.generated.resources.Res
import sizzle.shared.generated.resources.ic_heart_filled
import sizzle.shared.generated.resources.ic_heart_outlined
import sizzle.shared.generated.resources.ic_home_filled
import sizzle.shared.generated.resources.ic_home_outlined

@Composable
fun HomeView(
    onCardClick: (String) -> Unit
) {
    val viewModel = koinViewModel<HomeViewModel>()
    val state by viewModel.stateFlow.collectAsState()

    Scaffold(
        containerColor = AppColors.Mist,
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = state.index == 0,
                    onClick = {
                        viewModel.doAction(HomeEvents.ChangeIndex(0))
                    },
                    icon = {
                        Icon(
                            painter = if (state.index == 0) {
                                painterResource(Res.drawable.ic_home_filled)
                            } else {
                                painterResource(Res.drawable.ic_home_outlined)
                            },
                            contentDescription = null,
                        )
                    },
                    enabled = true,
                    label = { Text("Home") },
                    alwaysShowLabel = true,
                )
                NavigationBarItem(
                    selected = state.index == 1,
                    onClick = {
                        viewModel.doAction(HomeEvents.ChangeIndex(1))
                    },
                    icon = {
                        Icon(
                            painter = if (state.index == 1) {
                                painterResource(Res.drawable.ic_heart_filled)
                            } else {
                                painterResource(Res.drawable.ic_heart_outlined)
                            },
                            contentDescription = null,
                        )
                    },
                    enabled = true,
                    label = { Text("Save") },
                    alwaysShowLabel = true,
                )
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Mist)
                .padding(bottom = paddingValues.calculateBottomPadding()),
        ) {
            HeaderCard(paddingValues = paddingValues)
            when (state.index) {
                0 -> HomeTab(viewModel, onCardClick)
                1 -> SavedTab(viewModel, onCardClick)
            }
        }
    }
}
