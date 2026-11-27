package com.miniapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.miniapp.presentation.details_screen_module.DetailsScreen
import com.miniapp.presentation.main_screen_module.MainScreen
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object MainScreen : Route

    @Serializable
    data class DetailsScreen(val postId: Int) : Route
}

@Composable
fun NavigationRoot(
    modifier: Modifier = Modifier
) {
    val backStack = rememberNavBackStack(Route.MainScreen)

    NavDisplay(
        modifier = modifier, backStack = backStack, entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ), entryProvider = { key ->
            when (val route = key as Route) {
                Route.MainScreen -> {
                    NavEntry(key) {
                        MainScreen(
                            navigateToDetailsScreen = { postId ->
                                backStack.add(Route.DetailsScreen(postId))
                            })
                    }
                }

                is Route.DetailsScreen -> {
                    NavEntry(key) {
                        DetailsScreen(
                            postId = route.postId, navigateToMainScreen = {
                                if (backStack.size == 1) {
                                    backStack[0] = Route.MainScreen
                                } else {
                                    backStack.removeLastOrNull()
                                }
                            }
                        )
                    }
                }
            }
        }
    )
}
