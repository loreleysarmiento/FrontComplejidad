package com.example.complejidad.ui.screens.main

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.complejidad.navigation.Screen
import com.example.complejidad.viewmodel.AuthViewModel
import com.example.complejidad.viewmodel.RouteViewModel
import com.example.complejidad.viewmodel.UserViewModel

data class BottomNavItem(
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String
)

@Composable
fun MainScreen(
    authViewModel: AuthViewModel,
    routeViewModel: RouteViewModel,
    userViewModel: UserViewModel,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    
    val bottomNavItems = listOf(
        BottomNavItem(Screen.Home.route, Icons.Default.Search, "Buscar"),
        BottomNavItem(Screen.History.route, Icons.Default.History, "Historial"),
        BottomNavItem(Screen.Profile.route, Icons.Default.Person, "Perfil")
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                
                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            navController.navigate(item.route) {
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
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(
                route = Screen.Home.route,
                enterTransition = {
                    when (initialState.destination.route) {
                        Screen.History.route -> slideInHorizontally(
                            initialOffsetX = { -it },
                            animationSpec = tween(300)
                        ) + fadeIn(animationSpec = tween(300))
                        Screen.Profile.route -> slideInHorizontally(
                            initialOffsetX = { -it },
                            animationSpec = tween(300)
                        ) + fadeIn(animationSpec = tween(300))
                        else -> fadeIn(animationSpec = tween(300))
                    }
                },
                exitTransition = {
                    when (targetState.destination.route) {
                        Screen.History.route -> slideOutHorizontally(
                            targetOffsetX = { -it },
                            animationSpec = tween(300)
                        ) + fadeOut(animationSpec = tween(300))
                        Screen.Profile.route -> slideOutHorizontally(
                            targetOffsetX = { -it },
                            animationSpec = tween(300)
                        ) + fadeOut(animationSpec = tween(300))
                        else -> fadeOut(animationSpec = tween(300))
                    }
                }
            ) {
                HomeScreen(
                    routeViewModel = routeViewModel,
                    onNavigateToHistory = {
                        navController.navigate(Screen.History.route)
                    },
                    onNavigateToProfile = {
                        navController.navigate(Screen.Profile.route)
                    }
                )
            }

            composable(
                route = Screen.History.route,
                enterTransition = {
                    when (initialState.destination.route) {
                        Screen.Home.route -> slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = tween(300)
                        ) + fadeIn(animationSpec = tween(300))
                        Screen.Profile.route -> slideInHorizontally(
                            initialOffsetX = { -it },
                            animationSpec = tween(300)
                        ) + fadeIn(animationSpec = tween(300))
                        else -> fadeIn(animationSpec = tween(300))
                    }
                },
                exitTransition = {
                    when (targetState.destination.route) {
                        Screen.Home.route -> slideOutHorizontally(
                            targetOffsetX = { it },
                            animationSpec = tween(300)
                        ) + fadeOut(animationSpec = tween(300))
                        Screen.Profile.route -> slideOutHorizontally(
                            targetOffsetX = { -it },
                            animationSpec = tween(300)
                        ) + fadeOut(animationSpec = tween(300))
                        else -> fadeOut(animationSpec = tween(300))
                    }
                }
            ) {
                HistoryScreen(
                    routeViewModel = routeViewModel,
                    onNavigateBack = {
                        navController.navigate(Screen.Home.route)
                    }
                )
            }

            composable(
                route = Screen.Profile.route,
                enterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = tween(300)
                    ) + fadeIn(animationSpec = tween(300))
                },
                exitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = tween(300)
                    ) + fadeOut(animationSpec = tween(300))
                }
            ) {
                ProfileScreen(
                    authViewModel = authViewModel,
                    userViewModel = userViewModel,
                    onNavigateBack = {
                        navController.navigate(Screen.Home.route)
                    },
                    onLogout = onLogout
                )
            }
        }
    }
}
