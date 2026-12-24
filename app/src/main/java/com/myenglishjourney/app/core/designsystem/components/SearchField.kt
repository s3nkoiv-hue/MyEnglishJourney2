package com.myenglishjourney.app.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import com.myenglishjourney.app.R
import com.myenglishjourney.app.core.designsystem.IconSize
import com.myenglishjourney.app.core.designsystem.Spacing

/**
 * Lightweight pill-shaped search input. Chosen over the Material search bar
 * to stay compact, predictable and cheap to render.
 */
@Composable
fun MEJSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    focusRequester: FocusRequester? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, colorScheme.outlineVariant)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = Spacing.lg)
        ) {
            Icon(
                Icons.Rounded.Search,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(IconSize.sm)
            )
            Spacer(Modifier.width(Spacing.md))
            val fieldModifier = if (focusRequester != null) {
                Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
                    .padding(vertical = Spacing.md)
            } else {
                Modifier
                    .weight(1f)
                    .padding(vertical = Spacing.md)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = fieldModifier,
                textStyle = TextStyle.Default.copy(
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                    color = colorScheme.onSurface
                ),
                singleLine = true,
                cursorBrush = SolidColor(colorScheme.primary),
                decorationBox = { innerTextField ->
                    androidx.compose.foundation.layout.Box {
                        innerTextField()
                        if (value.isEmpty()) {
                            Text(
                                placeholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            )
            if (value.isNotEmpty()) {
                IconButton(
                    onClick = { onValueChange("") },
                    modifier = Modifier.size(IconSize.lg)
                ) {
                    Icon(
                        Icons.Rounded.Clear,
                        contentDescription = stringResource(R.string.action_clear),
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(IconSize.sm)
                    )
                }
            }
        }
    }
}
