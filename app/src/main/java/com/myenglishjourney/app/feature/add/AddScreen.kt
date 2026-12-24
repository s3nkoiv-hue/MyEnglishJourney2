package com.myenglishjourney.app.feature.add

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.myenglishjourney.app.R
import com.myenglishjourney.app.core.designsystem.Spacing
import com.myenglishjourney.app.core.designsystem.components.MEJCard
import com.myenglishjourney.app.core.util.labelRes
import com.myenglishjourney.app.domain.model.EntryType

/**
 * Central creation menu. Placeholder in Phase 1: it presents the specialized
 * templates; the editors themselves arrive in the next phase.
 */
@Composable
fun AddScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        item {
            Column {
                Text(stringResource(R.string.add_title), style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    stringResource(R.string.add_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(EntryType.entries) { type ->
            MEJCard(modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(type.labelRes()), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    stringResource(templateDescriptionRes(type)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
