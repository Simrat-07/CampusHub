package com.example.campushub.ui

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.campushub.ui.auth.AuthViewModel
import com.example.campushub.ui.auth.LoginScreen
import com.example.campushub.ui.events.EventDetailScreen
import com.example.campushub.ui.feed.FeedScreen
import com.example.campushub.ui.profile.ProfileScreen
import com.example.campushub.ui.home.HomeScreen
import com.example.campushub.ui.notifications.NotificationCenterScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object EventDetail : Screen("event_detail/{eventID}") {
        fun createRoute(eventID: String) = "event_detail/$eventID"
    }
    object Feed : Screen("feed")
    object Notifications : Screen("notifications")
    object Profile : Screen("profile")

}

@Composable
fun CampusHubApp(modifier: Modifier = Modifier,authViewModel: AuthViewModel = hiltViewModel(),targetRoute: String?=null,onRouteHandled:()-> Unit ={}) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    LaunchedEffect(targetRoute, currentRoute) {
        if (targetRoute != null && authViewModel.isUserLoggedIn && currentRoute != Screen.Login.route && currentRoute != null){
            navController.navigate(targetRoute)
            onRouteHandled()
        }
    }
    val startDestination = remember {
        if (authViewModel.isUserLoggedIn) Screen.Home.route else Screen.Login.route
    }
    Scaffold(
        modifier = modifier,
        bottomBar = {
            val showBottomBar = bottomItems.any {
                it.screen.route == currentRoute
            }
            if (showBottomBar){
                BottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        if (route == Screen.Home.route) {
                            if (currentRoute != Screen.Home.route &&
                                !navController.popBackStack(Screen.Home.route, false)
                            ) {
                                navController.navigate(Screen.Home.route) {
                                    launchSingleTop = true
                                }
                            }
                        } else {
                            navController.navigate(route) {
                                popUpTo(Screen.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }

                )
            }
        }
    ) {innerPadding->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onAuthSuccess = {
                        navController.navigate(
                            Screen.Home.route
                        ){
                            popUpTo(Screen.Login.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }
            composable(Screen.Home.route) {
                HomeScreen(
                    onEventClick = { eventID ->
                        navController.navigate(Screen.EventDetail.createRoute(eventID))
                    },
                    onProfileClick = {
                        navController.navigate(Screen.Profile.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Screen.EventDetail.route, arguments = listOf(navArgument("eventID") {
                type =
                    NavType.StringType
            })) {

                EventDetailScreen(

                    onBackClick = {
                        navController.popBackStack()
                    }
                )

            }
            composable(Screen.Feed.route) {
                FeedScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.Notifications.route){
                NotificationCenterScreen(
                    onBackClick = {

                        navController.popBackStack()
                    },
                    onNotificationClick = {targetRoute->
                        navController.navigate(targetRoute)
                    }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onEventClick = { eventId ->
                        navController.navigate(Screen.EventDetail.createRoute(eventId))
                    },
                    onLogout = {
                        authViewModel.signOut()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(navController.graph.id) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }

}