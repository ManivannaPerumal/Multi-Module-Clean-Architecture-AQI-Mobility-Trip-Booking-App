package com.mvldev.assignment.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.ui.preview.PreviewTheme
import com.mvldev.assignment.ui.theme.AppTextStyles

/** End-aligned AQI label and value used above the map. */
@Composable
fun AqiBadge(
    aqiText: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = dimensionResource(R.dimen.spacing_small)),
        horizontalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.spacing_medium),
            Alignment.End
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.aqi_label),
            style = AppTextStyles.titleBold,
            color = colorResource(R.color.aqi_label),
            textAlign = TextAlign.End
        )
        Text(
            text = aqiText,
            style = AppTextStyles.titleBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AqiBadgePreview() {
    PreviewTheme {
        AqiBadge(aqiText = "42")
    }
}

@Preview(showBackground = true)
@Composable
private fun AqiBadgeUnknownPreview() {
    PreviewTheme {
        AqiBadge(aqiText = stringResource(R.string.aqi_unknown))
    }
}
