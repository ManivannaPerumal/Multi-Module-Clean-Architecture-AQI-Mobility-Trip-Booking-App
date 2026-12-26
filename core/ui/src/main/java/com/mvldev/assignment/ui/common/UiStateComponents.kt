package com.mvldev.assignment.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.ui.preview.PreviewTheme

/** Full-screen progress indicator for loading UI states. */
@Composable
fun FullScreenLoading(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

/**
 * Full-screen error with retry. [messageRes] must come from `strings.xml`, not hardcoded text.
 *
 * @param messageRes error copy
 * @param onRetry invoked when the user taps Retry
 */
@Composable
fun FullScreenError(
    @StringRes messageRes: Int,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.spacing_large)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = onRetry,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_medium))
        ) {
            Text(text = stringResource(R.string.action_retry))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FullScreenLoadingPreview() {
    PreviewTheme {
        FullScreenLoading()
    }
}

@Preview(showBackground = true)
@Composable
private fun FullScreenErrorPreview() {
    PreviewTheme {
        FullScreenError(
            messageRes = R.string.error_network,
            onRetry = {}
        )
    }
}
