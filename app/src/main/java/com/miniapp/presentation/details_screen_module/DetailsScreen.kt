package com.miniapp.presentation.details_screen_module

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miniapp.network.response_structure.Comment
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.miniapp.network.response_structure.Post
import com.miniapp.presentation.common.LoadingError

@Composable
fun DetailsScreen(
    postId: Int,
    navigateToMainScreen: () -> Unit,
    modifier: Modifier = Modifier,
    detailsScreenViewModel: DetailsScreenViewModel = hiltViewModel<DetailsScreenViewModel, DetailsScreenViewModel.Factory>(
        creationCallback = { factory ->
            factory.create(postId)
        })
) {
    val screenState by detailsScreenViewModel.screenState.collectAsStateWithLifecycle()

    val context = LocalContext.current

    LaunchedEffect(detailsScreenViewModel) {
        detailsScreenViewModel.effect.collect { effect ->
            when (effect) {
                is Effect.ShowError -> {
                    Toast.makeText(
                        context, effect.message, Toast.LENGTH_SHORT
                    ).show()
                }

                Effect.NavigateToMainScreen -> {
                    navigateToMainScreen()
                }
            }
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxSize()
    )
    {
        when {
            screenState.isLoading -> {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }

            !screenState.isLoading && screenState.post == null -> {
                LoadingError(onRetryClick = {
                    detailsScreenViewModel.submitAction(Action.OnRetryButtonClick)
                })
            }

            else -> {
                LazyColumn(
                    modifier = modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        screenState.post?.let {
                            PostDetails(post = it)
                        }
                    }
                    items(
                        items = screenState.comments, key = { it.id }) { comment ->
                        CommentItem(comment = comment)
                    }
                }
            }

        }
    }
}

@Composable
fun PostDetails(
    post: Post,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .border(width = 2.dp, color = Color.Black, shape = shape)
            .clip(shape)
    ) {
        Text(text = post.title)
        Text(text = post.body)
    }
}


@Composable
fun CommentItem(
    comment: Comment,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(2.dp, Color.Black, shape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = comment.name,
            modifier = Modifier.fillMaxWidth(),
        )

        Text(
            text = comment.body,
            modifier = Modifier.fillMaxWidth(),
        )

        Text(
            text = comment.email,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
