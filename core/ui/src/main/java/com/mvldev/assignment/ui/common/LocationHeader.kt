package com.mvldev.assignment.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.ui.preview.PreviewTheme
import com.mvldev.assignment.ui.theme.AppTextStyles

/**
 * A/B slot letter plus a one-line title. Optional [content] sits under the title
 * (AQI, nickname, and similar detail rows).
 */
@Composable
fun LocationHeader(
    slotLabel: String,
    title: String,
    modifier: Modifier = Modifier,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.spacing_medium)),
        horizontalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.spacing_large)
        ),
        verticalAlignment = verticalAlignment
    ) {
        Text(
            text = slotLabel,
            style = AppTextStyles.headingBold,
            color = colorResource(R.color.black)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.spacing_medium)
            )
        ) {
            Text(
                text = title,
                style = AppTextStyles.headingBold,
                color = colorResource(R.color.black),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            content()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LocationHeaderTitleOnlyPreview() {
    PreviewTheme {
        LocationHeader(
            slotLabel = stringResource(R.string.slot_a),
            title = "Orchard Road",
            verticalAlignment = Alignment.CenterVertically
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LocationHeaderWithAqiPreview() {
    PreviewTheme {
        LocationHeader(
            slotLabel = stringResource(R.string.slot_b),
            title = "Marina Bay"
        ) {
            LabelValueRow(
                label = stringResource(R.string.aqi_label),
                value = "55"
            )
        }
    }
}
