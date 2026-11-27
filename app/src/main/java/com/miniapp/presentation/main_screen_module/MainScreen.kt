package com.miniapp.presentation.main_screen_module

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miniapp.R
import com.miniapp.network.PostWithAuthor
import com.miniapp.presentation.common.AppTopBar
import com.miniapp.presentation.common.LoadingError
import com.miniapp.presentation.theme.AppDimens

@Composable
fun MainScreen(
    navigateToDetailsScreen: (Int) -> Unit,
    modifier: Modifier = Modifier,
    mainScreenViewModel: MainScreenViewModel = hiltViewModel()
) {
    val screenState by mainScreenViewModel.screenState.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()
    val context = LocalContext.current

    LaunchedEffect(mainScreenViewModel) {
        mainScreenViewModel.effect.collect { effect ->
            when (effect) {
                is Effect.NavigateToDetails -> {
                    navigateToDetailsScreen(effect.postId)
                }

                is Effect.ShowError -> {
                    Toast.makeText(context, effect.messageResId, Toast.LENGTH_SHORT).show()
                }

                Effect.ScrollToTop -> {
                    lazyListState.animateScrollToItem(0)
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.posts_title),
                isRefreshInProgress = screenState.posts.isNotEmpty() && screenState.isLoading,
            )
        },
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                screenState.posts.isNotEmpty() -> {
                    LazyColumn(
                        state = lazyListState,
                        contentPadding = PaddingValues(AppDimens.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(AppDimens.spacingMedium),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(
                            items = screenState.posts, key = { it.post.id }) { postWithAuthor ->
                            PostItem(
                                postWithAuthor = postWithAuthor,
                                onPostClick = {
                                    mainScreenViewModel.submitAction(
                                        Action.OnPostClick(postWithAuthor.post.id)
                                    )
                                },
                            )
                        }
                    }
                    FeedActions(
                        onRefreshButtonClicked = {
                            mainScreenViewModel.submitAction(Action.OnRetryButtonClick)
                        },
                        onScrollToTopButtonClicked = {
                            mainScreenViewModel.submitAction(Action.OnScrollToTopButtonClick)
                        },
                        modifier = Modifier.align(alignment = Alignment.BottomEnd),
                    )
                }

                screenState.isLoading -> {
                    CircularProgressIndicator()
                }

                screenState.isError -> {
                    LoadingError(onRetryClick = {
                        mainScreenViewModel.submitAction(Action.OnRetryButtonClick)
                    })
                }

                else -> {
                    FeedActions(
                        onRefreshButtonClicked = {
                            mainScreenViewModel.submitAction(Action.OnRetryButtonClick)
                        },
                        onScrollToTopButtonClicked = {
                            mainScreenViewModel.submitAction(Action.OnScrollToTopButtonClick)
                        },
                        modifier = Modifier.align(alignment = Alignment.BottomEnd),
                    )
                }
            }
        }
    }
}

@Composable
fun PostItem(
    postWithAuthor: PostWithAuthor,
    onPostClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onPostClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(AppDimens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(AppDimens.spacingSmall),
        ) {
            Text(
                text = postWithAuthor.post.body,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(AppDimens.spacingSmall),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = postWithAuthor.post.title,
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                Text(
                    text = postWithAuthor.username ?: stringResource(R.string.unknown_user),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun FeedActions(
    modifier: Modifier = Modifier,
    onRefreshButtonClicked: () -> Unit,
    onScrollToTopButtonClicked: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(AppDimens.spacingMedium),
        modifier = modifier.padding(AppDimens.screenPadding),
    ) {
        FeedActionButton(
            icon = Icons.Default.Refresh,
            description = stringResource(R.string.refresh),
            onClick = onRefreshButtonClicked,
        )

        FeedActionButton(
            icon = Icons.Default.ArrowUpward,
            description = stringResource(R.string.scroll_to_top),
            onClick = onScrollToTopButtonClicked,
        )
    }
}

@Composable
private fun FeedActionButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(AppDimens.actionButtonSize),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
        )
    }
}
