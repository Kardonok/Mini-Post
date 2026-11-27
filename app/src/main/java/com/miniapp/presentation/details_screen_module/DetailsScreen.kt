package com.miniapp.presentation.details_screen_module

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miniapp.R
import com.miniapp.network.response_structure.Comment
import com.miniapp.network.response_structure.Post
import com.miniapp.presentation.common.AppTopBar
import com.miniapp.presentation.common.LoadingError
import com.miniapp.presentation.theme.AppDimens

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
    val isLandscape = LocalConfiguration.current.orientation ==
            Configuration.ORIENTATION_LANDSCAPE

    LaunchedEffect(detailsScreenViewModel) {
        detailsScreenViewModel.effect.collect { effect ->
            when (effect) {
                is Effect.ShowError -> {
                    Toast.makeText(context, effect.messageResId, Toast.LENGTH_SHORT).show()
                }

                Effect.NavigateToMainScreen -> {
                    navigateToMainScreen()
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.post_title),
                onBackClick = {
                    detailsScreenViewModel.submitAction(
                        Action.OnBackButtonClick
                    )
                }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                isLandscape && screenState.post != null -> {
                    Row(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        screenState.post?.let {
                            PostDetails(
                                post = it,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState())
                                    .padding(AppDimens.screenPadding)
                            )
                        }

                        VerticalDivider(
                            thickness = AppDimens.dividerThickness,
                            color = MaterialTheme.colorScheme.outline,
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = AppDimens.smallElevation,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .zIndex(1f)
                            ) {
                                Text(
                                    text = stringResource(R.string.comments_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(AppDimens.screenPadding),
                                )
                            }

                            LazyColumn(
                                contentPadding = PaddingValues(AppDimens.screenPadding),
                                verticalArrangement = Arrangement.spacedBy(
                                    AppDimens.spacingMedium
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                items(
                                    items = screenState.comments,
                                    key = { it.id },
                                ) { comment ->
                                    CommentItem(comment = comment)
                                }
                            }
                        }
                    }
                }

                screenState.post != null -> {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            shadowElevation = AppDimens.smallElevation,
                            modifier = Modifier
                                .fillMaxWidth()
                                .zIndex(1f),
                        ) {
                            Column {
                                screenState.post?.let {
                                    PostDetails(
                                        post = it,
                                        modifier = Modifier.padding(AppDimens.screenPadding)
                                    )
                                }

                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        modifier = Modifier.padding(AppDimens.screenPadding),
                                        text = stringResource(R.string.comments_title),
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                            }
                        }

                        LazyColumn(
                            contentPadding = PaddingValues(AppDimens.screenPadding),
                            verticalArrangement = Arrangement.spacedBy(AppDimens.spacingMedium),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        ) {
                            items(
                                items = screenState.comments, key = { it.id }) { comment ->
                                CommentItem(comment = comment)
                            }
                        }
                    }
                }

                screenState.isLoading -> {
                    CircularProgressIndicator()
                }

                screenState.isError -> {
                    LoadingError(onRetryClick = {
                        detailsScreenViewModel.submitAction(Action.OnRetryButtonClick)
                    })
                }
            }
        }
    }
}

@Composable
fun PostDetails(
    post: Post,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = post.title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth(),
        )

        HorizontalDivider(
            thickness = AppDimens.dividerThickness,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = AppDimens.spacingSmall),
        )

        Text(
            text = post.body,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun CommentItem(
    comment: Comment,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppDimens.spacingSmall),
            modifier = Modifier.padding(AppDimens.cardPadding),
        ) {
            Text(
                text = comment.name,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = comment.body,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = comment.email,
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
