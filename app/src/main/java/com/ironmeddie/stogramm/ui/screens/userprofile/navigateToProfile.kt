package com.ironmeddie.stogramm.ui.screens.userprofile

import androidx.navigation.NavController
import com.ironmeddie.stogramm.ui.navigation.userProfileNavigationRoute

fun NavController.navigateToProfile(id: String? = null) {
    this.navigate(userProfileNavigationRoute + "?id=${id}")
}