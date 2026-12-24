package com.myenglishjourney.app.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.List
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.myenglishjourney.app.R
import com.myenglishjourney.app.core.designsystem.Spacing
import com.myenglishjourney.app.domain.model.LibraryLayout

private val MaxContentWidth = 760.dp

/** Constrains readable content width on tablets and in landscape. */
fun Modifier.mejMaxContentWidth(): Modifier = widthIn(max = MaxContentWidth)

/**
 * Centers screen content horizontally on wide screens so phones keep the
 * familiar single-column layout while tablets get a readable column.
 */
@Composable
fun MEJCenteredContent(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(
            Modifier
                .fillMaxSize()
                .mejMaxContentWidth()
        ) {
            content()
        }
    }
}

/** Large screen title with an optional subtitle and trailing composable. */
@Composable
fun MEJScreenHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            if (subtitle != null) {
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing?.invoke()
    }
}

/** Icon toggle switching the library between list and grid layout. */
@Composable
fun MEJLayoutToggle(
    layout: LibraryLayout,
    onToggle: (LibraryLayout) -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = {
            onToggle(if (layout == LibraryLayout.LIST) LibraryLayout.GRID else LibraryLayout.LIST)
        },
        modifier = modifier
    ) {
        if (layout == LibraryLayout.LIST) {
            Icon(
                painterResource(R.drawable.ic_layout_grid),
                contentDescription = stringResource(R.string.library_layout_grid)
            )
        } else {
            Icon(
                Icons.Rounded.List,
                contentDescription = stringResource(R.string.library_layout_list)
            )
        }
    }
}
