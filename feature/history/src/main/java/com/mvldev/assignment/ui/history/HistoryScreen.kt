package com.mvldev.assignment.ui.history

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.domain.model.Booking
import com.mvldev.assignment.domain.model.sequentialSlotLabel
import com.mvldev.assignment.ui.common.AppDivider
import com.mvldev.assignment.ui.common.AppDividerLarge
import com.mvldev.assignment.ui.common.FullScreenError
import com.mvldev.assignment.ui.common.FullScreenLoading
import com.mvldev.assignment.ui.common.formatPrice
import com.mvldev.assignment.ui.test.TestTags
import com.mvldev.assignment.ui.preview.PreviewBooking
import com.mvldev.assignment.ui.preview.PreviewTheme
import com.mvldev.assignment.ui.theme.AppTextStyles

/**
 * Screen 4: current-month usage history from the mocked `GET /books` response.
 */
@Composable
fun HistoryScreen(
    onBookingSelected: () -> Unit,
    onBackToMap: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler {
        viewModel.clearTripSelection()
        onBackToMap()
    }
    LaunchedEffect(viewModel) {
        viewModel.navigateToMap.collect { onBookingSelected() }
    }
    HistoryScreenContent(
        uiState = uiState,
        onBookingClick = viewModel::onBookingSelected,
        onRetry = viewModel::retry
    )
}

/**
 * Stateless history UI for previews and tests. Does not create a ViewModel.
 */
@Composable
fun HistoryScreenContent(
    uiState: HistoryUiState,
    onBookingClick: (Booking) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentModifier = modifier.fillMaxSize()
    when (uiState) {
        HistoryUiState.Loading -> FullScreenLoading(modifier = contentModifier)
        is HistoryUiState.Error -> FullScreenError(
            messageRes = uiState.messageRes,
            onRetry = onRetry,
            modifier = contentModifier
        )
        is HistoryUiState.Success -> HistoryBody(
            uiState = uiState,
            onBookingClick = onBookingClick
        )
    }
}

@Composable
private fun HistoryBody(
    uiState: HistoryUiState.Success,
    onBookingClick: (Booking) -> Unit,
) {
    Column {
        HistorySummary(
            totalCount = uiState.totalCount,
            formattedTotalPrice = uiState.formattedTotalPrice
        )
        AppDividerLarge()
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag(TestTags.HISTORY_LIST),
            contentPadding = PaddingValues(
                dimensionResource(R.dimen.spacing_small)
            )
        ) {
            itemsIndexed(
                items = uiState.books,
                key = { _, booking -> booking.listKey }
            ) { index, booking ->
                HistoryRow(
                    booking = booking,
                    index = index,
                    onClick = { onBookingClick(booking) }
                )
                AppDivider()
            }
        }
    }
}

@Composable
private fun HistorySummary(
    totalCount: Int,
    formattedTotalPrice: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.history_row_height))
            .padding(dimensionResource(R.dimen.spacing_medium)),
        horizontalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.spacing_medium)
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SummaryStat(
            label = stringResource(R.string.history_total_count),
            value = totalCount.toString(),
            modifier = Modifier.weight(1f)
        )
        SummaryStat(
            label = stringResource(R.string.history_total_price),
            value = formattedTotalPrice,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.height(dimensionResource(R.dimen.map_action_button_height)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.spacing_medium)
        )
    ) {
        Text(
            text = label,
            style = AppTextStyles.metaBold,
            color = colorResource(R.color.history_stat_label),
            textAlign = TextAlign.Center
        )
        Text(
            text = value,
            style = AppTextStyles.headingBold,
            color = colorResource(R.color.black),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HistoryRow(
    booking: Booking,
    index: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.history_row_height))
            .testTag(TestTags.HISTORY_ROW)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(dimensionResource(R.dimen.spacing_medium)),
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.spacing_medium)
        )
    ) {
        HistoryLocationLine(
            slotLabel = sequentialSlotLabel(index * 2),
            title = booking.pointA.displayLabel
        )
        HistoryLocationLine(
            slotLabel = sequentialSlotLabel(index * 2 + 1),
            title = booking.pointB.displayLabel
        )
    }
}

@Composable
private fun HistoryLocationLine(
    slotLabel: String,
    title: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.spacing_large)
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = slotLabel,
            style = AppTextStyles.metaBold,
            color = colorResource(R.color.black),
            textAlign = TextAlign.Center
        )
        Text(
            text = title,
            style = AppTextStyles.metaBold,
            color = colorResource(R.color.black),
            textAlign = TextAlign.Start,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview(showBackground = false)
@Composable
private fun HistoryRowPreview() {
    PreviewTheme {
        HistoryRow(
            booking = PreviewBooking,
            index = 0,
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryLoadingPreview() {
    PreviewTheme {
        HistoryScreenContent(
            uiState = HistoryUiState.Loading,
            onBookingClick = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryErrorPreview() {
    PreviewTheme {
        HistoryScreenContent(
            uiState = HistoryUiState.Error(R.string.error_network),
            onBookingClick = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryEmptyPreview() {
    PreviewTheme {
        HistoryScreenContent(
            uiState = HistoryUiState.Success(
                books = emptyList(),
                totalCount = 0,
                formattedTotalPrice = formatPrice(0.0)
            ),
            onBookingClick = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HistorySuccessPreview() {
    PreviewTheme {
        HistoryScreenContent(
            uiState = HistoryUiState.Success(
                books = listOf(PreviewBooking),
                totalCount = 1,
                formattedTotalPrice = formatPrice(PreviewBooking.price)
            ),
            onBookingClick = {},
            onRetry = {}
        )
    }
}
