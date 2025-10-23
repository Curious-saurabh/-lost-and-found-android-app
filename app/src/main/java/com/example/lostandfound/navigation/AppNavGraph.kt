package com.example.lostandfound.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.lostandfound.ui.screens.auth.AuthScreen
import com.example.lostandfound.ui.screens.home.HomeScreen
import com.example.lostandfound.ui.screens.item.ItemDetailScreen
import com.example.lostandfound.ui.screens.item.ITEM_ID_SAVED_STATE_KEY

object Graph {
    const val AUTHENTICATION = "auth_graph"
    const val MAIN = "main_graph"
}

sealed class Route(val route: String) {
    object Auth : Route("auth_screen")
    object Home : Route("home_screen")
    object LostItems : Route("lost_items_screen")
    object FoundItems : Route("found_items_screen")
    object PostItem : Route("post_item_screen")
    object Notifications : Route("notifications_screen")
    object Profile : Route("profile_screen")
    object ItemDetail : Route("item_detail_screen/{$ITEM_ID_SAVED_STATE_KEY}") {
        fun createRoute(itemId: String) = "item_detail_screen/$itemId"
    }
}

@Composable
fun AppNavGraph(
    navController: NavHostController
) {
    NavHost(navController = navController, startDestination = Graph.AUTHENTICATION) {
        authenticationGraph(navController = navController)
        mainGraph(navController = navController)
    }
}

fun NavGraphBuilder.authenticationGraph(navController: NavHostController) {
    navigation(startDestination = Route.Auth.route, route = Graph.AUTHENTICATION) {
        composable(Route.Auth.route) {
            AuthScreen(onAuthSuccess = { navController.navigate(Graph.MAIN) { popUpTo(Graph.AUTHENTICATION) { inclusive = true } } })
        }
    }
}

fun NavGraphBuilder.mainGraph(navController: NavHostController) {
    navigation(startDestination = Route.Home.route, route = Graph.MAIN) {
        composable(Route.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(
            route = Route.ItemDetail.route,
            arguments = listOf(navArgument(ITEM_ID_SAVED_STATE_KEY) { type = NavType.StringType })
        ) {
            ItemDetailScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
