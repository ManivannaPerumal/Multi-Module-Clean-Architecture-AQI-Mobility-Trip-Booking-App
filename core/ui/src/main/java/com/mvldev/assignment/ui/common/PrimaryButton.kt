package com.mvldev.assignment.ui.common

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.ui.preview.PreviewTheme
import com.mvldev.assignment.ui.theme.AppTextStyles

/**
 * Yellow primary action. Height, width, and test tags are applied by the caller
 * via [modifier]. Disabled colors match the enabled ones so a saving shimmer does not grey out.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = dimensionResource(R.dimen.map_panel_button_padding_horizontal),
        vertical = dimensionResource(R.dimen.map_panel_button_padding_vertical)
    )
) {
    val shape = RoundedCornerShape(dimensionResource(R.dimen.map_action_button_corner))
    val buttonColor = colorResource(R.color.book_button)
    val contentColor = colorResource(R.color.book_button_text)
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.clip(shape),
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor,
            contentColor = contentColor,
            disabledContainerColor = buttonColor,
            disabledContentColor = contentColor
        ),
        contentPadding = contentPadding,
        shape = shape
    ) {
        Text(
            text = text,
            style = AppTextStyles.labelBold,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PrimaryButtonPreview() {
    PreviewTheme {
        PrimaryButton(
            text = stringResource(R.string.action_book),
            onClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.map_action_button_height))
        )
    }
}
