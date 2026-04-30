package com.wolff.rickipedia.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.wolff.rickipedia.detail.DetailScreen
import com.wolff.rickipedia.search.SearchScreen
import kotlinx.serialization.Serializable

@Serializable
data object SearchRoute

@Serializable
data object DetailRoute

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun NavGraph() {
    val navController = rememberNavController()

    SharedTransitionLayout {
        NavHost(
            navController = navController,
            startDestination = SearchRoute,
            modifier = Modifier.fillMaxSize()
        ) {
            composable<SearchRoute> {
                SearchScreen(
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@composable,
                    onCharacterClick = { navController.navigate(DetailRoute) }
                )
            }
            composable<DetailRoute> {
                DetailScreen(
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@composable,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
