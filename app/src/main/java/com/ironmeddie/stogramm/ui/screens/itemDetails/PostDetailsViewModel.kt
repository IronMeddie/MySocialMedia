package com.ironmeddie.stogramm.ui.screens.itemDetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ironmeddie.stogramm.data.data.utils.Const
import com.ironmeddie.stogramm.data.domain.models.PostWithAuthor
import com.ironmeddie.stogramm.data.domain.use_case.delete_post.DeletePostUseCase
import com.ironmeddie.stogramm.data.domain.use_case.get_posts_use_case.GetPostByIdUseCase
import com.ironmeddie.stogramm.data.domain.use_case.like_use_case.LikeUseCase
import com.ironmeddie.stogramm.data.domain.utils.DataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPostByIdUseCase: GetPostByIdUseCase,
    private val deletePostUseCase: DeletePostUseCase,
    private val likeUseCase: LikeUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<DataState<PostWithAuthor>>(DataState.Loading)
    val state = _state.asStateFlow()

    init {
        val id = savedStateHandle.get<String>(Const.ITEM_ID)
        getPost(id ?: "")
    }

    fun getPost(id: String) {
        getPostByIdUseCase(id).onEach {
            _state.value = DataState.Success(it)
        }.catch {

        }.launchIn(viewModelScope)
    }

    fun deletePost(id: String) {
        viewModelScope.launch {
            deletePostUseCase(id)
        }
    }

    fun like(post: PostWithAuthor) {
        viewModelScope.launch {
            likeUseCase(post)
        }
    }
}

