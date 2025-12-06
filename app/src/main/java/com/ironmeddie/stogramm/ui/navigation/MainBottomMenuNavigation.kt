package com.ironmeddie.stogramm.ui.navigation


import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.ironmeddie.stogramm.feature_notifications.NavigationDestination
import com.ironmeddie.stogramm.feature_notifications.NotificationScreen
import com.ironmeddie.stogramm.ui.screens.itemDetails.navigateToItemDetails
import com.ironmeddie.stogramm.ui.screens.newsfeed.NewsFeedScreen
import com.ironmeddie.stogramm.ui.screens.userprofile.Profile
import com.ironmeddie.stogramm.ui.screens.userprofile.navigateToProfile


const val mainScreenNavigationRoute = "main_screen_route"
const val newsFeedNavigationRoute = "news_feed_screen_route"
const val userProfileNavigationRoute = "profile_screen_route"
const val NotificationNavigationRoute = "notification_screen_route"


fun NavController.navigateToMainScreen(navOptions: NavOptions? = null) {
    this.navigate(mainScreenNavigationRoute, navOptions)
}

fun NavGraphBuilder.mainScreen(navController: NavController) {

    navigation(route = mainScreenNavigationRoute, startDestination = newsFeedNavigationRoute) {
        composable(route = newsFeedNavigationRoute) {
            NewsFeedScreen(navController = navController)
        }
        composable(
            route = userProfileNavigationRoute + "?id={id}", arguments = listOf(
                navArgument(name = "id") {
                    type = NavType.StringType
                    defaultValue = ""
                })
        ) {
            Profile(navController)
        }

        composable(route = NotificationNavigationRoute) {
            NotificationScreen(navigateTo = {
                when (it) {
                    is NavigationDestination.Profile -> navController.navigateToProfile(it.userId)
                    is NavigationDestination.Post -> navController.navigateToItemDetails(it.postId)
                }
            })


        }
    }


}



