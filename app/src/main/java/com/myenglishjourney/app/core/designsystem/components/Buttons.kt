package com.myenglishjourney.app.core.designsystem.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

enum class MEJButtonVariant { FILLED, TONAL, OUTLINED, TEXT }

/** Unified button with consistent typography and shape. */
@Composable
fun MEJButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: MEJButtonVariant = MEJButtonVariant.FILLED,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val content: @Composable RowScope.() -> Unit = {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null)
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
    when (variant) {
        MEJButtonVariant.FILLED -> Button(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
        MEJButtonVariant.TONAL -> FilledTonalButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
        MEJButtonVariant.OUTLINED -> OutlinedButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
        MEJButtonVariant.TEXT -> TextButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
    }
}

/** Standard icon button. */
@Composable
fun MEJIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(icon, contentDescription = contentDescription)
    }
}

private val sampleIcon = Icons.Outlined.Add // referenced to keep icon import when unused in this file
