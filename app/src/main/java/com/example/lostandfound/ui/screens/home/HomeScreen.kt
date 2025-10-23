package com.example.lostandfound.ui.screens.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.lostandfound.navigation.Route
import com.example.lostandfound.ui.screens.home.found.FoundItemsScreen
import com.example.lostandfound.ui.screens.home.lost.LostItemsScreen
import com.example.lostandfound.ui.screens.home.notifications.NotificationsScreen
import com.example.lostandfound.ui.screens.home.post.PostItemScreen
import com.example.lostandfound.ui.screens.home.profile.ProfileScreen
import com.example.lostandfound.ui.theme.LostAndFoundTheme

sealed class BottomNavItem(val route: String, val icon: ImageVector, val label: String) {
    object Lost : BottomNavItem(Route.LostItems.route, Icons.Default.Search, "Lost")
    object Found : BottomNavItem(Route.FoundItems.route, Icons.Default.Home, "Found")
    object Post : BottomNavItem(Route.PostItem.route, Icons.Default.Add, "Post")
    object Notifications : BottomNavItem(Route.Notifications.route, Icons.Default.Notifications, "Notifications")
    object Profile : BottomNavItem(Route.Profile.route, Icons.Default.Person, "Profile")
}

@Composable
fun HomeScreen(navController: NavHostController) {
    val bottomBarNavController = rememberNavController()
    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = bottomBarNavController)
        }
    ) { paddingValues ->
        HomeNavGraph(
            mainNavController = navController,
            bottomBarNavController = bottomBarNavController,
            paddingValues = paddingValues
        )
    }
}

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        BottomNavItem.Lost,
        BottomNavItem.Found,
        BottomNavItem.Post,
        BottomNavItem.Notifications,
        BottomNavItem.Profile
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        items.forEach { screen ->
            NavigationBarItem(
                icon = { Icon(screen.icon, contentDescription = screen.label) },
                label = { Text(screen.label) },
                selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

@Composable
fun HomeNavGraph(
    mainNavController: NavHostController,
    bottomBarNavController: NavHostController,
    paddingValues: PaddingValues
) {
    NavHost(
        navController = bottomBarNavController,
        startDestination = BottomNavItem.Lost.route,
        modifier = Modifier.padding(paddingValues)
    ) {
        composable(BottomNavItem.Lost.route) {
            LostItemsScreen(onItemClick = { itemId -> mainNavController.navigate(Route.ItemDetail.createRoute(itemId)) })
        }
        composable(BottomNavItem.Found.route) {
            FoundItemsScreen(onItemClick = { itemId -> mainNavController.navigate(Route.ItemDetail.createRoute(itemId)) })
        }
        composable(BottomNavItem.Post.route) {
            PostItemScreen()
        }
        composable(BottomNavItem.Notifications.route) {
            NotificationsScreen()
        }
        composable(BottomNavItem.Profile.route) {
            ProfileScreen()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewHomeScreen() {
    // This preview will not work as it requires a NavController.
    // To fix, you could create a dummy NavController for the preview.
    // LostAndFoundTheme {
    //     HomeScreen(navController = rememberNavController())
    // }
}
