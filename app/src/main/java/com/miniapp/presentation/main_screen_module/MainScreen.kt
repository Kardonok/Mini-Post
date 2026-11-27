package com.miniapp.presentation.main_screen_module

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miniapp.network.PostWithAuthor
import com.miniapp.presentation.common.LoadingError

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
                    Toast.makeText(
                        context, effect.message, Toast.LENGTH_SHORT
                    ).show()
                }

                Effect.ScrollToTop -> {
                    lazyListState.animateScrollToItem(0)
                }
            }
        }
    }

    Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize()) {
        when {
            screenState.isLoading -> {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }

            !screenState.isLoading && screenState.posts.isEmpty() -> {
                LoadingError(onRetryClick = {
                    mainScreenViewModel.submitAction(Action.OnRetryButtonClick)
                })
            }

            else -> {
                LazyColumn(
                    modifier = modifier.fillMaxSize(),
                    state = lazyListState,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        items = screenState.posts, key = { it.post.id }) { postWithAuthor ->
                        PostItem(postWithAuthor = postWithAuthor, onPostClick = {
                            mainScreenViewModel.submitAction(Action.OnPostClick(postWithAuthor.post.id))
                        })
                    }
                }

                FeedActions(
                    modifier = Modifier.align(alignment = Alignment.BottomEnd),
                    onRefreshButtonClicked = { mainScreenViewModel.submitAction(Action.OnRetryButtonClick) },
                    onScrollToTopButtonClicked = { mainScreenViewModel.submitAction(Action.OnScrollToTopButtonClick) },
                )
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
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onPostClick)
            .border(2.dp, Color.Black, shape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = postWithAuthor.post.body,
            modifier = Modifier.fillMaxWidth(),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = postWithAuthor.post.title,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Start,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = postWithAuthor.username,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FeedActions(
    modifier: Modifier = Modifier,
    onRefreshButtonClicked: () -> Unit,
    onScrollToTopButtonClicked: () -> Unit
) {
    Column(modifier = modifier.padding(16.dp)) {
        FilledIconButton(onClick = onRefreshButtonClicked, modifier = Modifier.size(50.dp)) {
            Icon(Icons.Default.Refresh, contentDescription = "refresh")
        }
        Spacer(modifier = Modifier.height(16.dp))
        FilledIconButton(onClick = onScrollToTopButtonClicked, modifier = Modifier.size(50.dp)) {
            Icon(Icons.Default.ArrowUpward, contentDescription = "uplift")
        }
    }
}
