package com.miniapp.presentation.details_screen_module

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miniapp.R
import com.miniapp.network.Repository
import com.miniapp.network.response_structure.Comment
import com.miniapp.network.response_structure.Post
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface Action {
    data object OnBackButtonClick : Action
    data object OnRetryButtonClick : Action
}

sealed interface Effect {
    data class ShowError(@StringRes val messageResId: Int) : Effect
    data object NavigateToMainScreen : Effect
}

data class ScreenState(
    val post: Post? = null,
    val comments: List<Comment> = emptyList(),
    val isLoading: Boolean = false,
    val isError: Boolean = false,
)

@HiltViewModel(assistedFactory = DetailsScreenViewModel.Factory::class)
class DetailsScreenViewModel @AssistedInject constructor(
    @Assisted private val postId: Int,
    private val repository: Repository
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(postId: Int): DetailsScreenViewModel
    }

    private val _screenState = MutableStateFlow(ScreenState())
    val screenState = _screenState.asStateFlow()

    private val _intent: Channel<Action> = Channel()
    private val intent = _intent.receiveAsFlow()

    private val _effect: Channel<Effect> = Channel()
    val effect = _effect.receiveAsFlow()

    init {
        intent.onEach { action -> onAction(action) }.launchIn(viewModelScope)

        loadPost()
    }

    private suspend fun onAction(action: Action) {
        when (action) {
            Action.OnBackButtonClick -> {
                _effect.send(Effect.NavigateToMainScreen)
            }

            Action.OnRetryButtonClick -> {
                loadPost()
            }
        }
    }

    fun submitAction(action: Action) {
        viewModelScope.launch {
            _intent.send(action)
        }
    }

    private fun loadPost() {
        viewModelScope.launch {
            if (_screenState.value.isLoading) return@launch

            _screenState.update {
                it.copy(
                    isLoading = true,
                    isError = false,
                )
            }

            val postDeferred = async { repository.getPost(postId) }
            val commentsDeferred = async { repository.getAllComments(postId) }

            val post = postDeferred.await()
            val comments = commentsDeferred.await()

            val isSuccess = post.isSuccess && comments.isSuccess

            _screenState.update {
                if (isSuccess) {
                    it.copy(
                        post = post.getOrThrow(),
                        comments = comments.getOrThrow(),
                        isLoading = false,
                        isError = false,
                    )
                } else {
                    it.copy(
                        isLoading = false,
                        isError = true,
                    )
                }
            }

            when {
                post.isFailure -> {
                    _effect.send(Effect.ShowError(R.string.error_loading_post))
                }

                comments.isFailure -> {
                    _effect.send(Effect.ShowError(R.string.error_loading_comments))
                }
            }
        }
    }
}
