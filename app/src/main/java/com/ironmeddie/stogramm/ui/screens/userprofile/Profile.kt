package com.ironmeddie.stogramm.ui.screens.userprofile

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ironmeddie.stogramm.data.domain.utils.DataState
import com.ironmeddie.stogramm.feature_feed.FeedItem
import com.ironmeddie.stogramm.registerscreen.navigation.navigateToLoginScreen
import com.ironmeddie.stogramm.ui.screens.itemDetails.navigateToItemDetails

@Composable
fun Profile(navController: NavController, viewModel: ProfileViewModel = hiltViewModel()) {
    val state = viewModel.state.collectAsState().value

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        if (state is DataState.Success) {
            item {

                TopBarProfile(state.data.user.username ?: "unknown") {
                    viewModel.logOut()
                    navController.navigateToLoginScreen()
                }
            }
            item {
                HeaderProfile(state.data) { uri -> viewModel.updateAvatar(uri) }
            }
            item { ProfileDescription(state.data) }

            items(state.data.posts) { post ->
                var news by remember { mutableStateOf(post) }
                FeedItem(
                    post = news,
                    onClikToAuthor = { /*TODO*/ },
                    onClikToBody = { navController.navigateToItemDetails(post.post.id) },
                    onLike = {
                        news = news.copy(liked = !news.liked)
                        viewModel.like(post)
                    },
                    onClikComment = { /*TODO*/ },
                    onClikDelete = { viewModel.deletePosto(post.post.id) },
                    onClikShare = {/*TODO*/ },
                    onClickToPhoto = {/*TODO*/ }
                )
            }
        }
    }
}