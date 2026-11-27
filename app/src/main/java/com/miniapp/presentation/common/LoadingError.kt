package com.miniapp.presentation.common

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.miniapp.R
import com.miniapp.presentation.theme.AppDimens

@Composable
fun LoadingError(
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
    @StringRes messageResId: Int = R.string.loading_error
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppDimens.spacingSmall),
        modifier = modifier,
    ) {
        Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = null,
        )

        Text(text = stringResource(messageResId))

        Button(onClick = onRetryClick) {
            Text(text = stringResource(R.string.retry))
        }
    }
}
