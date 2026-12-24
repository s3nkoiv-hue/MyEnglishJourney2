package com.myenglishjourney.app.feature.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.annotation.StringRes
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myenglishjourney.app.LocalAppContainer
import com.myenglishjourney.app.R
import com.myenglishjourney.app.core.designsystem.IconSize
import com.myenglishjourney.app.core.designsystem.Spacing
import com.myenglishjourney.app.core.designsystem.components.EntryGridCard
import com.myenglishjourney.app.core.designsystem.components.EntryListItem
import com.myenglishjourney.app.core.designsystem.components.MEJCenteredContent
import com.myenglishjourney.app.core.designsystem.components.MEJChip
import com.myenglishjourney.app.core.designsystem.components.MEJClickableCard
import com.myenglishjourney.app.core.designsystem.components.MEJEmptyState
import com.myenglishjourney.app.core.designsystem.components.MEJLayoutToggle
import com.myenglishjourney.app.core.designsystem.components.MEJLoading
import com.myenglishjourney.app.domain.model.Category
import com.myenglishjourney.app.domain.model.Entry
import com.myenglishjourney.app.domain.model.KnowledgeCollection
import com.myenglishjourney.app.domain.model.LibraryLayout
import com.myenglishjourney.app.domain.model.Tag

private const val TAB_BROWSE = 0
private const val TAB_FAVORITES = 1
private const val TAB_COLLECTIONS = 2
private const val TAB_TAGS = 3

/**
 * Library hub: search entry point, colored category cards and four tabs
 * (Browse, Favorites, Collections, Tags). List/grid layout follows the
 * persisted preference.
 */
@Composable
fun LibraryScreen(
    onOpenSearch: () -> Unit,
    onOpenEntry: (Long) -> Unit,
    onOpenCategory: (Long) -> Unit,
    onOpenTag: (Long) -> Unit,
    onOpenCollection: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val container = LocalAppContainer.current
    val viewModel: LibraryViewModel = viewModel {
        LibraryViewModel(
            container.entryRepository,
            container.taxonomyRepository,
            container.userPreferencesStore
        )
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val layout by viewModel.layout.collectAsStateWithLifecycle()

    MEJCenteredContent(modifier = modifier.statusBarsPadding()) {
        LibraryContent(
            state = state,
            layout = layout,
            onToggleLayout = viewModel::setLayout,
            onOpenSearch = onOpenSearch,
            onOpenEntry = onOpenEntry,
            onOpenCategory = onOpenCategory,
            onOpenTag = onOpenTag,
            onOpenCollection = onOpenCollection
        )
    }
}

@Composable
private fun LibraryContent(
    state: LibraryUiState,
    layout: LibraryLayout,
    onToggleLayout: (LibraryLayout) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenEntry: (Long) -> Unit,
    onOpenCategory: (Long) -> Unit,
    onOpenTag: (Long) -> Unit,
    onOpenCollection: (Long) -> Unit
) {
    if (state.isLoading) {
        MEJLoading()
        return
    }
    state.error?.let { error ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            MEJEmptyState(title = stringResource(R.string.error_generic_title), message = error)
        }
        return
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.library_tab_browse),
        stringResource(R.string.library_tab_favorites),
        stringResource(R.string.library_tab_collections),
        stringResource(R.string.library_tab_tags)
    )

    Column(Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = Spacing.lg)
        ) {
            Text(
                stringResource(R.string.library_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f)
            )
            MEJLayoutToggle(layout = layout, onToggle = onToggleLayout)
        }
        Spacer(Modifier.height(Spacing.md))
        LibrarySearchPill(
            hint = stringResource(R.string.library_search_hint),
            onClick = onOpenSearch,
            modifier = Modifier.padding(horizontal = Spacing.lg)
        )
        if (state.categories.isNotEmpty()) {
            Spacer(Modifier.height(Spacing.md))
            LazyRow(
                contentPadding = PaddingValues(horizontal = Spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                items(state.categories, key = { it.id }) { category ->
                    CategoryCard(
                        category = category,
                        entryCount = state.categoryCounts[category.id] ?: 0,
                        onClick = { onOpenCategory(category.id) }
                    )
                }
            }
        }
        Spacer(Modifier.height(Spacing.md))
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            title,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
        }
        Box(Modifier.weight(1f)) {
            when (selectedTab) {
                TAB_BROWSE -> BrowseContent(state.entries, layout, onOpenEntry)
                TAB_FAVORITES -> FavoritesContent(state.favorites, onOpenEntry)
                TAB_COLLECTIONS -> CollectionsContent(state.collections, state.collectionCounts, onOpenCollection)
                TAB_TAGS -> TagsContent(state.tags, state.tagCounts, onOpenTag)
            }
        }
    }
}

@Composable
private fun BrowseContent(
    entries: List<Entry>,
    layout: LibraryLayout,
    onOpenEntry: (Long) -> Unit
) {
    if (entries.isEmpty()) {
        PaddedEmptyState(R.string.library_empty_browse_title, R.string.library_empty_browse_message)
        return
    }
    if (layout == LibraryLayout.GRID) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(160.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(Spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            gridItems(entries, key = { it.id }) { entry ->
                EntryGridCard(entry = entry, onClick = { onOpenEntry(entry.id) })
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            items(entries, key = { it.id }) { entry ->
                EntryListItem(entry = entry, onClick = { onOpenEntry(entry.id) })
            }
        }
    }
}

@Composable
private fun FavoritesContent(
    favorites: List<Entry>,
    onOpenEntry: (Long) -> Unit
) {
    if (favorites.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(Spacing.lg), contentAlignment = Alignment.Center) {
            MEJEmptyState(
                title = stringResource(R.string.library_empty_favorites_title),
                message = stringResource(R.string.library_empty_favorites_message),
                icon = Icons.Outlined.FavoriteBorder
            )
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        items(favorites, key = { it.id }) { entry ->
            EntryListItem(entry = entry, onClick = { onOpenEntry(entry.id) })
        }
    }
}

@Composable
private fun CollectionsContent(
    collections: List<KnowledgeCollection>,
    counts: Map<Long, Int>,
    onOpenCollection: (Long) -> Unit
) {
    if (collections.isEmpty()) {
        PaddedEmptyState(R.string.library_empty_collections_title, R.string.library_empty_collections_message)
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        items(collections, key = { it.id }) { collection ->
            MEJClickableCard(
                onClick = { onOpenCollection(collection.id) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(collection.name, style = MaterialTheme.typography.titleMedium)
                        collection.description?.let { description ->
                            Spacer(Modifier.height(Spacing.xs))
                            Text(
                                description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.width(Spacing.md))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Text(
                            stringResource(R.string.library_collection_count, counts[collection.id] ?: 0),
                            Modifier.padding(horizontal = Spacing.md, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagsContent(
    tags: List<Tag>,
    counts: Map<Long, Int>,
    onOpenTag: (Long) -> Unit
) {
    if (tags.isEmpty()) {
        PaddedEmptyState(R.string.library_empty_tags_title, R.string.library_empty_tags_message)
        return
    }
    FlowRow(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        tags.forEach { tag ->
            MEJChip(
                text = tag.name + " \u00B7 " + (counts[tag.id] ?: 0),
                onClick = { onOpenTag(tag.id) }
            )
        }
    }
}

@Composable
private fun PaddedEmptyState(@StringRes titleRes: Int, @StringRes messageRes: Int) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        contentAlignment = Alignment.Center
    ) {
        MEJEmptyState(
            title = stringResource(titleRes),
            message = stringResource(messageRes)
        )
    }
}

@Composable
private fun CategoryCard(
    category: Category,
    entryCount: Int,
    onClick: () -> Unit
) {
    val hue = category.colorArgb?.let { Color(it) } ?: MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = hue.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(Spacing.md)) {
            Box(
                Modifier
                    .size(10.dp)
                    .background(hue, CircleShape)
            )
            Spacer(Modifier.height(Spacing.md))
            Text(
                category.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(Spacing.xs))
            Text(
                stringResource(R.string.library_category_count, entryCount),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LibrarySearchPill(
    hint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md)
        ) {
            Icon(
                Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(IconSize.sm)
            )
            Spacer(Modifier.width(Spacing.md))
            Text(
                hint,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}
