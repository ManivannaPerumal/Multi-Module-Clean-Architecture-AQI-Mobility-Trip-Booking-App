package com.mvldev.assignment.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.ui.preview.PreviewTheme
import com.mvldev.assignment.ui.theme.AppTextStyles

/** Plain clickable list row: single-line ellipsis text with vertical padding, no chip chrome. */
@Composable
fun ClickableTextRow(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    slotLabel: String? = null
) {
    val rowModifier = modifier
        .fillMaxWidth()
        .clickable(role = Role.Button, onClick = onClick)
        .padding(vertical = dimensionResource(R.dimen.spacing_medium))
    if (slotLabel == null) {
        Text(
            text = text,
            style = AppTextStyles.labelBold,
            color = colorResource(R.color.black),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = rowModifier
        )
    } else {
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.spacing_large)
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = slotLabel,
                style = AppTextStyles.labelBold,
                color = colorResource(R.color.black)
            )
            Text(
                text = text,
                style = AppTextStyles.labelBold,
                color = colorResource(R.color.black),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ClickableTextRowPreview() {
    PreviewTheme {
        ClickableTextRow(
            text = "Marina Bay",
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ClickableTextRowWithSlotPreview() {
    PreviewTheme {
        ClickableTextRow(
            text = "Marina Bay",
            slotLabel = "B",
            onClick = {}
        )
    }
}
