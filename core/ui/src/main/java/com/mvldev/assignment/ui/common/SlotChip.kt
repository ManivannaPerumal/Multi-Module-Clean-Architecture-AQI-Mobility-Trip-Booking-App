package com.mvldev.assignment.ui.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.ui.preview.PreviewTheme
import com.mvldev.assignment.ui.theme.AppTextStyles

/** Clickable map A/B chip: grey rounded background and a single ellipsis label. */
@Composable
fun SlotChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(dimensionResource(R.dimen.slot_chip_corner))
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        shape = shape,
        color = colorResource(R.color.slot_chip_background)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = text,
                style = AppTextStyles.labelBold,
                color = colorResource(R.color.black),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(dimensionResource(R.dimen.spacing_medium))
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SlotChipPreview() {
    PreviewTheme {
        SlotChip(
            text = "Orchard Road",
            onClick = {}
        )
    }
}
