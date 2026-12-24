package com.myenglishjourney.app.feature.add

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.myenglishjourney.app.R
import com.myenglishjourney.app.core.designsystem.Spacing
import com.myenglishjourney.app.core.designsystem.components.MEJCenteredContent
import com.myenglishjourney.app.core.designsystem.components.MEJScreenHeader
import com.myenglishjourney.app.core.designsystem.components.MEJTypeIconTile
import com.myenglishjourney.app.core.util.labelRes
import com.myenglishjourney.app.domain.model.EntryType

/**
 * Central creation menu: every entry type gets its own editor in this phase.
 * The grid reflows from one column on phones to multiple on tablets.
 */
@Composable
fun AddScreen(
    onOpenEditor: (EntryType) -> Unit,
    modifier: Modifier = Modifier
) {
    MEJCenteredContent(modifier = modifier.statusBarsPadding()) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(320.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(Spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    MEJScreenHeader(
                        title = stringResource(R.string.add_title),
                        subtitle = stringResource(R.string.add_subtitle)
                    )
                    Spacer(Modifier.height(Spacing.xl))
                    Text(
                        stringResource(R.string.add_section_templates),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(Spacing.md))
                }
            }
            gridItems(EntryType.entries, key = { it.name }) { type ->
                EntryTypeCard(
                    type = type,
                    onClick = { onOpenEditor(type) }
                )
            }
        }
    }
}

@Composable
private fun EntryTypeCard(
    type: EntryType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            Modifier.padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MEJTypeIconTile(type = type)
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(type.labelRes()),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    stringResource(templateDescriptionRes(type)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@StringRes
private fun templateDescriptionRes(type: EntryType): Int = when (type) {
    EntryType.VOCABULARY -> R.string.add_template_vocabulary
    EntryType.GRAMMAR -> R.string.add_template_grammar
    EntryType.NOTE -> R.string.add_template_note
    EntryType.ARTICLE -> R.string.add_template_article
    EntryType.FACT -> R.string.add_template_fact
    EntryType.HISTORY -> R.string.add_template_history
    EntryType.DISCOVERY -> R.string.add_template_discovery
    EntryType.OTHER -> R.string.add_template_other
}
