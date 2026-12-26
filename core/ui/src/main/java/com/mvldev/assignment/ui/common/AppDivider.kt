package com.mvldev.assignment.ui.common

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.ui.preview.PreviewTheme

/** Horizontal rule using the shared booking divider color. */
@Composable
fun AppDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        color = colorResource(R.color.booking_divider)
    )
}

/** Thick horizontal rule using the shared booking divider color. */
@Composable
fun AppDividerLarge(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 8.dp,
        color = colorResource(R.color.booking_divider)
    )
}

@Preview
@Composable
private fun AppDividerPreview() {
    PreviewTheme {
        AppDivider()
    }
}
