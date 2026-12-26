package com.mvldev.assignment.ui.booking

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.domain.model.BookedLocation
import com.mvldev.assignment.ui.common.AppDivider
import com.mvldev.assignment.ui.common.LabelValueRow
import com.mvldev.assignment.ui.common.LocationHeader
import com.mvldev.assignment.ui.common.PrimaryButton
import com.mvldev.assignment.ui.test.TestTags
import com.mvldev.assignment.ui.preview.PreviewBooking
import com.mvldev.assignment.ui.preview.PreviewTheme
import com.mvldev.assignment.ui.theme.AppTextStyles

/**
 * Screen 3: A/B summary and price from the mocked `POST /books` response.
 */
@Composable
fun BookingScreen(
    onConfirm: () -> Unit,
    onBackToMap: () -> Unit,
    viewModel: BookingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler {
        viewModel.clearTripSelection()
        onBackToMap()
    }
    BookingScreenContent(
        uiState = uiState,
        onConfirm = onConfirm
    )
}

@Composable
fun BookingScreenContent(
    uiState: BookingUiState,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val booking = uiState.booking
    val confirmDescription = stringResource(R.string.action_continue_description)

    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        LocationSection(
            slotLabel = stringResource(R.string.slot_a),
            location = booking?.pointA
        )
        AppDivider(
            modifier = Modifier.padding(vertical = dimensionResource(R.dimen.spacing_small))
        )
        LocationSection(
            slotLabel = stringResource(R.string.slot_b),
            location = booking?.pointB
        )
        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.map_action_button_height))
                .padding(dimensionResource(R.dimen.spacing_medium)),
            horizontalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.spacing_large)
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.price_label),
                style = AppTextStyles.headingBold,
                color = colorResource(R.color.aqi_label)
            )
            Text(
                text = uiState.formattedPrice,
                style = AppTextStyles.headingBold,
                color = colorResource(R.color.black),
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
        }
        PrimaryButton(
            text = stringResource(R.string.action_confirm),
            onClick = onConfirm,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.spacing_small))
                .padding(dimensionResource(R.dimen.spacing_medium))
                .height(dimensionResource(R.dimen.map_action_button_height))
                .testTag(TestTags.BOOKING_CONFIRM)
                .semantics { contentDescription = confirmDescription }
        )
    }
}

@Composable
private fun LocationSection(
    slotLabel: String,
    location: BookedLocation?,
    modifier: Modifier = Modifier
) {
    val aqiText = location?.aqi?.toString() ?: stringResource(R.string.aqi_unknown)
    LocationHeader(
        slotLabel = slotLabel,
        title = location?.name.orEmpty(),
        modifier = modifier
    ) {
        LabelValueRow(
            label = stringResource(R.string.aqi_label),
            value = aqiText
        )
        LabelValueRow(
            label = stringResource(R.string.nickname_placeholder),
            value = location?.nickname?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.value_not_set)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BookingFilledPreview() {
    PreviewTheme {
        BookingScreenContent(
            uiState = BookingUiState(booking = PreviewBooking),
            onConfirm = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BookingEmptyPreview() {
    PreviewTheme {
        BookingScreenContent(
            uiState = BookingUiState(booking = null),
            onConfirm = {}
        )
    }
}
