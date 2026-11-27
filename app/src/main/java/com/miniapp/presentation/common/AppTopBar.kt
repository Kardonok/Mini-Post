package com.miniapp.presentation.common

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import com.miniapp.R
import com.miniapp.presentation.theme.AppDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    isRefreshInProgress: Boolean = false,
    onBackClick: (() -> Unit)? = null,
) {
    TopAppBar(
        modifier = modifier.shadow(AppDimens.smallElevation),
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                    )
                }
            }
        },
        actions = {
            if (isRefreshInProgress) {
                CircularProgressIndicator(
                    modifier = Modifier.size(AppDimens.spacingLarge),
                    strokeWidth = AppDimens.dividerThickness,
                )
                Spacer(modifier = Modifier.width(AppDimens.spacingLarge))
            }
        },
    )
}
