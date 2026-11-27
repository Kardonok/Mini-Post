package com.miniapp.presentation.main_screen_module

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miniapp.R
import com.miniapp.network.PostWithAuthor
import com.miniapp.network.Repository
import com.miniapp.presentation.main_screen_module.Effect.*
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface Action {
    data class OnPostClick(val postId: Int) : Action
    data object OnRetryButtonClick : Action
    data object OnScrollToTopButtonClick : Action
}

sealed interface Effect {
    data class ShowError(@StringRes val messageResId: Int) : Effect
    data class NavigateToDetails(val postId: Int) : Effect
    data object ScrollToTop : Effect
}

data class ScreenState(
    val posts: List<PostWithAuthor> = emptyList(),
    val isLoading: Boolean = false,
    val isError: Boolean = false,
)

@HiltViewModel
class MainScreenViewModel @Inject constructor(private val repository: Repository) : ViewModel() {
    private val _screenState = MutableStateFlow(ScreenState())
    val screenState = _screenState.asStateFlow()

    private val _intent: Channel<Action> = Channel()
    private val intent = _intent.receiveAsFlow()

    private val _effect: Channel<Effect> = Channel()
    val effect = _effect.receiveAsFlow()

    init {
        intent.onEach { action -> onAction(action) }.launchIn(viewModelScope)

        loadPosts()
    }

    private suspend fun onAction(action: Action) {
        when (action) {
            is Action.OnPostClick -> {
                _effect.send(
                    NavigateToDetails(action.postId)
                )
            }

            Action.OnRetryButtonClick -> {
                loadPosts()
            }

            Action.OnScrollToTopButtonClick -> {
                _effect.send(Effect.ScrollToTop)
            }
        }
    }

    fun submitAction(action: Action) {
        viewModelScope.launch {
            _intent.send(action)
        }
    }

    private fun loadPosts() {
        viewModelScope.launch {
            if (_screenState.value.isLoading) return@launch

            _screenState.update {
                it.copy(
                    isLoading = true,
                    isError = false,
                )
            }

            repository.getAllPosts()
                .onSuccess { posts ->
                    _screenState.update {
                        it.copy(
                            posts = posts,
                            isLoading = false,
                            isError = false,
                        )
                    }
                }
                .onFailure {
                    _screenState.update {
                        it.copy(
                            isLoading = false,
                            isError = true,
                        )
                    }

                    _effect.send(
                        Effect.ShowError(R.string.error_loading_posts)
                    )
                }
        }
    }
}
