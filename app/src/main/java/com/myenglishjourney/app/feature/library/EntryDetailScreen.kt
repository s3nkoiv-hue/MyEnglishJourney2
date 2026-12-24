package com.myenglishjourney.app.feature.library

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myenglishjourney.app.LocalAppContainer
import com.myenglishjourney.app.R
import com.myenglishjourney.app.core.designsystem.IconSize
import com.myenglishjourney.app.core.designsystem.Spacing
import com.myenglishjourney.app.core.designsystem.components.EntryListItem
import com.myenglishjourney.app.core.designsystem.components.EntryTypeBadge
import com.myenglishjourney.app.core.designsystem.components.MEJCard
import com.myenglishjourney.app.core.designsystem.components.MEJClickableCard
import com.myenglishjourney.app.core.designsystem.components.MEJChip
import com.myenglishjourney.app.core.designsystem.components.MEJEmptyState
import com.myenglishjourney.app.core.designsystem.components.MEJLoading
import com.myenglishjourney.app.core.designsystem.components.MEJSectionTitle
import com.myenglishjourney.app.core.designsystem.components.MEJTopBar
import com.myenglishjourney.app.core.designsystem.components.ReviewStatusBadge
import com.myenglishjourney.app.core.util.TimeFormat
import com.myenglishjourney.app.domain.model.Entry
import com.myenglishjourney.app.domain.model.ReviewStatus
import com.myenglishjourney.app.domain.model.Tag
import com.myenglishjourney.app.domain.model.VocabularyDetails
import com.myenglishjourney.app.domain.repository.EntryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EntryDetailUiState(
    val entry: Entry? = null,
    val related: List<Entry> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class EntryDetailViewModel(
    private val entryId: Long,
    private val entryRepository: EntryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EntryDetailUiState())
    val uiState: StateFlow<EntryDetailUiState> = _uiState.asStateFlow()

    init {
        // Feeds the Home "Continue exploring" widget: a real lastViewedAt stamp.
        viewModelScope.launch { entryRepository.markViewed(entryId) }
        viewModelScope.launch {
            try {
                combine(
                    entryRepository.observeEntry(entryId),
                    entryRepository.observeRelations(entryId),
                    entryRepository.observeRecentEntries(limit = 200)
                ) { entry, relations, recent ->
                    val recentById = recent.associateBy { it.id }
                    val related = relations.mapNotNull { relation ->
                        val otherId = if (relation.fromEntryId == entryId) {
                            relation.toEntryId
                        } else {
                            relation.fromEntryId
                        }
                        recentById[otherId]
                    }
                    EntryDetailUiState(entry = entry, related = related, isLoading = false)
                }.collect { state -> _uiState.value = state }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Unexpected error")
                }
            }
        }
    }

    fun toggleFavorite() {
        val entry = _uiState.value.entry ?: return
        viewModelScope.launch { entryRepository.setFavorite(entry.id, !entry.isFavorite) }
    }

    fun toggleBookmark() {
        val entry = _uiState.value.entry ?: return
        viewModelScope.launch { entryRepository.setBookmarked(entry.id, !entry.isBookmarked) }
    }

    /** Cycles New, Learning, Familiar, Mastered; unset entries start at New. */
    fun cycleReviewStatus() {
        val entry = _uiState.value.entry ?: return
        val next = when (entry.reviewStatus) {
            null -> ReviewStatus.NEW
            ReviewStatus.NEW -> ReviewStatus.LEARNING
            ReviewStatus.LEARNING -> ReviewStatus.FAMILIAR
            ReviewStatus.FAMILIAR -> ReviewStatus.MASTERED
            ReviewStatus.MASTERED -> ReviewStatus.NEW
        }
        viewModelScope.launch { entryRepository.setReviewStatus(entry.id, next) }
    }
}

/**
 * Entry detail: full content for any type, working favorite/bookmark and
 * review-status controls, related entries and source link.
 */
@Composable
fun EntryDetailScreen(
    entryId: Long,
    onBack: () -> Unit,
    onOpenEntry: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val container = LocalAppContainer.current
    val viewModel: EntryDetailViewModel = viewModel(key = "entry_detail_$entryId") {
        EntryDetailViewModel(entryId, container.entryRepository)
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val entry = state.entry

    Column(modifier = modifier.fillMaxSize().navigationBarsPadding()) {
        MEJTopBar(
            title = stringResource(R.string.entry_detail_title),
            onBack = onBack,
            actions = {
                IconButton(onClick = viewModel::toggleBookmark) {
                    val bookmarked = entry?.isBookmarked == true
                    Icon(
                        Icons.Rounded.Star,
                        contentDescription = stringResource(
                            if (bookmarked) R.string.entry_bookmark_remove else R.string.entry_bookmark_add
                        ),
                        tint = if (bookmarked) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                IconButton(onClick = viewModel::toggleFavorite) {
                    val favorite = entry?.isFavorite == true
                    if (favorite) {
                        Icon(
                            Icons.Rounded.Favorite,
                            contentDescription = stringResource(R.string.entry_favorite_remove),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Icon(
                            Icons.Rounded.FavoriteBorder,
                            contentDescription = stringResource(R.string.entry_favorite_add),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        )
        when {
            state.isLoading -> MEJLoading()
            state.error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                MEJEmptyState(
                    title = stringResource(R.string.error_generic_title),
                    message = state.error ?: ""
                )
            }
            entry == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                MEJEmptyState(
                    title = stringResource(R.string.entry_not_found_title),
                    message = stringResource(R.string.entry_not_found_message)
                )
            }
            else -> EntryDetailContent(
                entry = entry,
                related = state.related,
                onOpenEntry = onOpenEntry,
                onCycleReview = viewModel::cycleReviewStatus
            )
        }
    }
}

@Composable
private fun EntryDetailContent(
    entry: Entry,
    related: List<Entry>,
    onOpenEntry: (Long) -> Unit,
    onCycleReview: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        item { EntryHeader(entry) }
        entry.vocabulary?.let { vocabulary -> item { VocabularyCard(vocabulary) } }
        entry.notes?.let { notes -> item { NotesCard(notes) } }
        entry.sourceUrl?.let { url -> item { SourceCard(url) } }
        if (entry.tags.isNotEmpty()) {
            item { TagsCard(entry.tags) }
        }
        item { ReviewCard(entry.reviewStatus, onCycleReview) }
        if (related.isNotEmpty()) {
            item { MEJSectionTitle(stringResource(R.string.entry_section_related)) }
            items(related, key = { it.id }) { relatedEntry ->
                EntryListItem(
                    entry = relatedEntry,
                    onClick = { onOpenEntry(relatedEntry.id) }
                )
            }
        }
    }
}

@Composable
private fun EntryHeader(entry: Entry) {
    Column {
        EntryTypeBadge(type = entry.type)
        Spacer(Modifier.height(Spacing.md))
        Text(entry.title, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(Spacing.xs))
        val categoryLabel =
            entry.categoryName ?: stringResource(R.string.entry_category_uncategorized)
        val meta = categoryLabel + " \u00B7 " +
            stringResource(R.string.entry_meta_updated, TimeFormat.formatDate(entry.updatedAt))
        Text(
            meta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun VocabularyCard(vocabulary: VocabularyDetails) {
    MEJCard(modifier = Modifier.fillMaxWidth()) {
        MEJSectionTitle(stringResource(R.string.entry_section_details))
        Spacer(Modifier.height(Spacing.md))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                vocabulary.word,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            vocabulary.partOfSpeech?.let { partOfSpeech ->
                Spacer(Modifier.width(Spacing.sm))
                MEJChip(text = partOfSpeech)
            }
        }
        vocabulary.phonetic?.let { phonetic ->
            Spacer(Modifier.height(Spacing.xs))
            Text(
                phonetic,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        vocabulary.definition?.let { definition ->
            Spacer(Modifier.height(Spacing.md))
            Text(definition, style = MaterialTheme.typography.bodyMedium)
        }
        vocabulary.example?.let { example ->
            Spacer(Modifier.height(Spacing.md))
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Text(
                    example,
                    Modifier
                        .fillMaxWidth()
                        .padding(Spacing.md),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (vocabulary.synonyms.isNotEmpty()) {
            Spacer(Modifier.height(Spacing.md))
            SynonymsRow(vocabulary.synonyms)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SynonymsRow(synonyms: List<String>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        synonyms.forEach { synonym -> MEJChip(text = synonym) }
    }
}

@Composable
private fun NotesCard(notes: String) {
    MEJCard(modifier = Modifier.fillMaxWidth()) {
        MEJSectionTitle(stringResource(R.string.entry_section_notes))
        Spacer(Modifier.height(Spacing.md))
        Text(
            notes.ifBlank { stringResource(R.string.entry_no_notes) },
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun SourceCard(url: String) {
    val context = LocalContext.current
    MEJClickableCard(
        onClick = {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (_: Exception) {
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(R.drawable.ic_open_link),
                contentDescription = stringResource(R.string.action_open_link),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(IconSize.sm)
            )
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.entry_source),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    url,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagsCard(tags: List<Tag>) {
    MEJCard(modifier = Modifier.fillMaxWidth()) {
        MEJSectionTitle(stringResource(R.string.entry_section_tags))
        Spacer(Modifier.height(Spacing.md))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            tags.forEach { tag -> MEJChip(text = tag.name) }
        }
    }
}

@Composable
private fun ReviewCard(status: ReviewStatus?, onCycle: () -> Unit) {
    MEJClickableCard(onClick = onCycle, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.entry_review_label),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    stringResource(R.string.entry_review_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(Spacing.md))
            if (status != null) {
                ReviewStatusBadge(status = status)
            } else {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(IconSize.sm)
                )
            }
        }
    }
}
