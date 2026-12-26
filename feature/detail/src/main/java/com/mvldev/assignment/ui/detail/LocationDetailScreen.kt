package com.mvldev.assignment.ui.detail

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.ui.common.LabelValueRow
import com.mvldev.assignment.ui.common.LocationHeader
import com.mvldev.assignment.ui.common.PrimaryButton
import com.mvldev.assignment.ui.test.TestTags
import com.mvldev.assignment.ui.preview.PreviewLocationA
import com.mvldev.assignment.ui.preview.PreviewLocationB
import com.mvldev.assignment.ui.preview.PreviewTheme
import com.mvldev.assignment.ui.theme.AppTextStyles

/**
 * Screen 2: selected A/B point, optional nickname, confirm back to Screen 1.
 */
@Composable
fun LocationDetailScreen(
    onBack: () -> Unit,
    viewModel: LocationDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LocationDetailScreenContent(
        uiState = uiState,
        onNicknameChange = viewModel::onNicknameChange,
        onConfirm = {
            viewModel.onConfirm()
            onBack()
        }
    )
}

@Composable
fun LocationDetailScreenContent(
    uiState: LocationDetailUiState,
    onNicknameChange: (String) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val slotLabel = stringResource(
        if (uiState.slot == LocationSlot.A) R.string.slot_a else R.string.slot_b
    )
    val aqiText = uiState.location?.airQuality?.value?.toString()
        ?: stringResource(R.string.aqi_unknown)
    val fieldShape = RoundedCornerShape(dimensionResource(R.dimen.slot_chip_corner))
    val borderColor = colorResource(R.color.nickname_field_border)
    val onSurface = colorResource(R.color.black)
    val confirmDescription = stringResource(R.string.action_confirm_description)

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        LocationHeader(
            slotLabel = slotLabel,
            title = uiState.location?.address.orEmpty(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
        ) {
            LabelValueRow(
                label = stringResource(R.string.aqi_label),
                value = aqiText
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .imePadding()
                .padding(dimensionResource(R.dimen.spacing_medium)),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.spacing_large)
            )
        ) {
            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = onSurface,
                unfocusedTextColor = onSurface,
                focusedPlaceholderColor = onSurface,
                unfocusedPlaceholderColor = onSurface,
                focusedBorderColor = borderColor,
                unfocusedBorderColor = borderColor,
                cursorColor = onSurface
            )
            val fieldInteractionSource = remember { MutableInteractionSource() }
            BasicTextField(
                value = uiState.nickname,
                onValueChange = onNicknameChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.map_action_button_height))
                    .testTag(TestTags.DETAIL_NICKNAME),
                textStyle = AppTextStyles.labelBold.copy(color = onSurface),
                singleLine = true,
                cursorBrush = SolidColor(onSurface),
                interactionSource = fieldInteractionSource,
                decorationBox = { innerTextField ->
                    OutlinedTextFieldDefaults.DecorationBox(
                        value = uiState.nickname,
                        innerTextField = innerTextField,
                        enabled = true,
                        singleLine = true,
                        visualTransformation = VisualTransformation.None,
                        interactionSource = fieldInteractionSource,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.nickname_placeholder),
                                style = AppTextStyles.labelBold,
                                color = onSurface
                            )
                        },
                        colors = fieldColors,
                        contentPadding = PaddingValues(
                            horizontal = dimensionResource(
                                R.dimen.map_panel_button_padding_horizontal
                            ),
                            vertical = dimensionResource(
                                R.dimen.map_panel_button_padding_vertical
                            )
                        ),
                        container = {
                            OutlinedTextFieldDefaults.Container(
                                enabled = true,
                                isError = false,
                                interactionSource = fieldInteractionSource,
                                colors = fieldColors,
                                shape = fieldShape,
                                focusedBorderThickness = 1.dp,
                                unfocusedBorderThickness = 1.dp
                            )
                        }
                    )
                }
            )
            PrimaryButton(
                text = stringResource(R.string.action_confirm),
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.map_action_button_height))
                    .testTag(TestTags.DETAIL_CONFIRM)
                    .semantics { contentDescription = confirmDescription }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LocationDetailSlotAPreview() {
    PreviewTheme {
        LocationDetailScreenContent(
            uiState = LocationDetailUiState(
                slot = LocationSlot.A,
                location = PreviewLocationB,
                nickname = ""
            ),
            onNicknameChange = {},
            onConfirm = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LocationDetailWithNicknamePreview() {
    PreviewTheme {
        LocationDetailScreenContent(
            uiState = LocationDetailUiState(
                slot = LocationSlot.B,
                location = PreviewLocationA,
                nickname = "home"
            ),
            onNicknameChange = {},
            onConfirm = {}
        )
    }
}
