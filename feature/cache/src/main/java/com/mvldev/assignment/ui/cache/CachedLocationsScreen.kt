package com.mvldev.assignment.ui.cache

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.domain.model.CoordinateKey
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.model.sequentialSlotLabel
import com.mvldev.assignment.ui.common.AppDivider
import com.mvldev.assignment.ui.common.ClickableTextRow
import com.mvldev.assignment.ui.preview.PreviewLocationA
import com.mvldev.assignment.ui.preview.PreviewLocationB
import com.mvldev.assignment.ui.preview.PreviewTheme
import com.mvldev.assignment.ui.theme.AppTextStyles

/**
 * Screen 5: pick a previously searched location to fill A or B.
 */
@Composable
fun CachedLocationsScreen(
    onLocationApplied: () -> Unit,
    viewModel: CachedLocationsViewModel = hiltViewModel()
) {
    val locations by viewModel.locations.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.navigateBack.collect { onLocationApplied() }
    }
    CachedLocationsContent(
        uiState = CachedLocationsUiState(
            slot = viewModel.slot,
            locations = locations
        ),
        onSelect = viewModel::onSelect
    )
}

@Composable
fun CachedLocationsContent(
    uiState: CachedLocationsUiState,
    onSelect: (SavedLocation) -> Unit,
    modifier: Modifier = Modifier
) {
    val titleRes = if (uiState.slot == LocationSlot.A) R.string.action_set_a else R.string.action_set_b
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.spacing_medium))
    ) {
        Text(
            text = stringResource(titleRes),
            style = AppTextStyles.titleBold,
            color = colorResource(R.color.black),
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_medium))
        )
        if (uiState.locations.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.cache_empty),
                    style = AppTextStyles.labelBold,
                    color = colorResource(R.color.aqi_label),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                itemsIndexed(
                    items = uiState.locations,
                    key = { _, location ->
                        CoordinateKey.from(
                            location.point.latitude,
                            location.point.longitude
                        ).listKey
                    }
                ) { index, location ->
                    ClickableTextRow(
                        text = location.displayLabel,
                        slotLabel = sequentialSlotLabel(index),
                        onClick = { onSelect(location) }
                    )
                    AppDivider()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CachedLocationsEmptyPreview() {
    PreviewTheme {
        CachedLocationsContent(
            uiState = CachedLocationsUiState(
                slot = LocationSlot.A,
                locations = emptyList()
            ),
            onSelect = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CachedLocationsListPreview() {
    PreviewTheme {
        CachedLocationsContent(
            uiState = CachedLocationsUiState(
                slot = LocationSlot.A,
                locations = listOf(PreviewLocationA, PreviewLocationB)
            ),
            onSelect = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CachedLocationsSetBPreview() {
    PreviewTheme {
        CachedLocationsContent(
            uiState = CachedLocationsUiState(
                slot = LocationSlot.B,
                locations = listOf(PreviewLocationA, PreviewLocationB)
            ),
            onSelect = {}
        )
    }
}
