package com.ironmeddie.stogramm.ui.screens.newsfeed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ironmeddie.stogramm.data.domain.utils.DataState
import com.ironmeddie.stogramm.feature_add_friend.navigation.navigateToSearchScreen
import com.ironmeddie.stogramm.feature_feed.FeedItem
import com.ironmeddie.stogramm.feature_new_post.presentation.navigation.navigateToNewPostScreen
import com.ironmeddie.stogramm.ui.screens.itemDetails.navigateToItemDetails
import com.ironmeddie.stogramm.ui.screens.userprofile.navigateToProfile


@OptIn(ExperimentalMaterialApi::class)
@Composable
fun NewsFeedScreen(
    viewModel: ListVM = hiltViewModel(),
    navController: NavController,
) {
    val state = viewModel.tasks.collectAsState().value
    val refreshing = viewModel.loading.collectAsState().value
    val refresgState = rememberPullRefreshState(refreshing, viewModel::getNews)
    Scaffold(
        topBar = {
            Row(
                Modifier
                    .fillMaxWidth()
                    .shadow(12.dp)
                    .background(MaterialTheme.colors.background),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Stogramm",
                    style = MaterialTheme.typography.h6,
                    modifier = Modifier.padding(start = 16.dp)
                )
                Row(modifier = Modifier.padding(end = 16.dp)) {
                    IconButton(onClick = { navController.navigateToNewPostScreen() }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "new post"
                        )
                    }
                    IconButton(onClick = { navController.navigateToSearchScreen() }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "search"
                        )
                    }
                }
            }

        }) { paddingValues ->
        Box(
            Modifier
                .pullRefresh(refresgState)
                .fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.padding(paddingValues)
            ) {
                when (state) {
                    is DataState.Success -> {
                        items(state.data, key = { it.post.id }) { post ->
                            var news by remember { mutableStateOf(post) }
                            FeedItem(
                                news,
                                onClikToAuthor = { navController.navigateToProfile(post.author.id) },
                                onClikToBody = { navController.navigateToItemDetails(post.post.id) },
                                onLike = {
                                    news = news.copy(liked = !news.liked)
                                    viewModel.liked(post)
                                },
                                onClikComment = {},
                                onClikShare = {},
                                onClikDelete = { viewModel.deletePost(post.post.id) },
                                onClickToPhoto = {},
                            )
                        }
                    }

                    is DataState.Loading -> {

                    }

                    is DataState.Error -> {
                        // todo show snackbar with action retry
                        item {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = state.message)
                            }
                        }
                    }
                }
            }
            PullRefreshIndicator(refreshing, refresgState, Modifier.align(Alignment.TopCenter))
        }
    }
}
