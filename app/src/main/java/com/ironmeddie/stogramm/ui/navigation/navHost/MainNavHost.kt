package com.ironmeddie.stogramm.ui.navigation.navHost

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavOptions
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ironmeddie.stogramm.feature_add_friend.navigation.searchFriendsScreen
import com.ironmeddie.stogramm.feature_new_post.presentation.navigation.newPostScreen
import com.ironmeddie.stogramm.ui.navigation.NotificationNavigationRoute
import com.ironmeddie.stogramm.ui.navigation.bottomNavigationMenu.BottomNavigation
import com.ironmeddie.stogramm.ui.navigation.mainScreen
import com.ironmeddie.stogramm.ui.navigation.mainScreenNavigationRoute
import com.ironmeddie.stogramm.ui.navigation.navigateToMainScreen
import com.ironmeddie.stogramm.ui.navigation.newsFeedNavigationRoute
import com.ironmeddie.stogramm.ui.navigation.userProfileNavigationRoute
import com.ironmeddie.stogramm.ui.screens.CheckAuthViewModel
import com.ironmeddie.stogramm.ui.screens.itemDetails.ItemViewerScreenRoute
import com.ironmeddie.stogramm.ui.screens.itemDetails.LentaItemWatch
import com.ironmeddie.stogramm.ui.screens.photowatch.PhotoWatch
import com.ironmeddie.stogramm.ui.screens.photowatch.photoViewerRoute
import com.ironmeddie.stogramm.ui.screens.splash.Splash
import com.ironmeddie.stogramm.ui.screens.userprofile.navigateToProfile
import com.ironmeddie.stogramm.registerscreen.navigation.loginScreen
import com.ironmeddie.stogramm.registerscreen.navigation.navigateToLoginScreen

@Composable
fun MainNavHost(checkAuthViewModel: CheckAuthViewModel = hiltViewModel()) {

//    val listOfBottomScreens =
//        listOf(newsFeedNavigationRoute, userProfileNavigationRoute, NotificationNavigationRoute)
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottombar =
        currentDestination?.route?.contains(newsFeedNavigationRoute) == true || currentDestination?.route?.contains(
            userProfileNavigationRoute
        ) == true || currentDestination?.route?.contains(NotificationNavigationRoute) == true

    Scaffold(bottomBar = {
        if (bottombar) {
            BottomNavigation(navController)
        }
    }, modifier = Modifier.fillMaxSize()) { innerPadding ->
        LaunchedEffect(key1 = true) {
            if (checkAuthViewModel.checkAuth() == false) {
                navController.navigateToLoginScreen()
            }
        }
        NavHost(
            navController = navController,
            startDestination = mainScreenNavigationRoute,
            Modifier.padding(innerPadding).padding(top = 26.dp)
        ) {
            loginScreen(
                navController = navController,
                onRegistrationComplete = {
                    navController.navigateToMainScreen(
                        NavOptions.Builder().setLaunchSingleTop(true)
                            .setPopUpTo(navController.graph.id, true).build()
                    )
                })
            composable(ItemViewerScreenRoute) {
                LentaItemWatch(navController)
            }
            composable(
                photoViewerRoute + "?id={id}", arguments = listOf(
                    navArgument(name = "id") {
                        type = NavType.StringType
                        defaultValue = "-1"
                    })
            ) {
                PhotoWatch()
            }
            mainScreen(navController)
            newPostScreen(navController)
            Splash()
            searchFriendsScreen() {
                navController.navigateToProfile(it)
            }
        }
    }
}