package com.ironmeddie.stogramm.ui.screens.itemDetails

import androidx.navigation.NavController

fun NavController.navigateToItemDetails(id: String) {
    this.navigate(ItemViewerScreenRoute + "/${id}")
}