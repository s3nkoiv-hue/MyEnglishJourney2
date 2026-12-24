package com.myenglishjourney.app.feature.add

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myenglishjourney.app.LocalAppContainer
import com.myenglishjourney.app.R
import com.myenglishjourney.app.core.designsystem.Spacing
import com.myenglishjourney.app.core.designsystem.components.MEJButton
import com.myenglishjourney.app.core.designsystem.components.MEJButtonVariant
import com.myenglishjourney.app.core.designsystem.components.MEJChip
import com.myenglishjourney.app.core.designsystem.components.MEJInfoBanner
import com.myenglishjourney.app.core.designsystem.components.MEJTextField
import com.myenglishjourney.app.core.designsystem.components.MEJTopBar
import com.myenglishjourney.app.core.util.labelRes
import com.myenglishjourney.app.domain.model.Category
import com.myenglishjourney.app.domain.model.EntryType
import com.myenglishjourney.app.domain.repository.TaxonomyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Editor form state. Two generic long fields (A/B) are mapped to type-specific
 * labels by [fieldALabel] and [fieldBLabel], keeping one ViewModel for all
 * eight editors while each editor still feels specialized.
 */
data class EditorUiState(
    val type: EntryType = EntryType.OTHER,
    val title: String = "",
    val fieldA: String = "",
    val fieldB: String = "",
    val phonetic: String = "",
    val partOfSpeech: String? = null,
    val synonyms: String = "",
    val notes: String = "",
    val sourceUrl: String = "",
    val tags: String = "",
    val categoryId: Long? = null,
    val categories: List<Category> = emptyList()
)

class EntryEditorViewModel(
    val type: EntryType,
    taxonomyRepository: TaxonomyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState(type = type))
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                taxonomyRepository.observeCategories()
                    .collect { categories ->
                        _uiState.update { it.copy(categories = categories) }
                    }
            } catch (_: Exception) {
                // A failing category list must never block the editor.
            }
        }
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value) }
    }

    fun onFieldAChange(value: String) {
        _uiState.update { it.copy(fieldA = value) }
    }

    fun onFieldBChange(value: String) {
        _uiState.update { it.copy(fieldB = value) }
    }

    fun onPhoneticChange(value: String) {
        _uiState.update { it.copy(phonetic = value) }
    }

    fun onSelectPartOfSpeech(value: String?) {
        _uiState.update { it.copy(partOfSpeech = value) }
    }

    fun onSynonymsChange(value: String) {
        _uiState.update { it.copy(synonyms = value) }
    }

    fun onNotesChange(value: String) {
        _uiState.update { it.copy(notes = value) }
    }

    fun onSourceUrlChange(value: String) {
        _uiState.update { it.copy(sourceUrl = value) }
    }

    fun onTagsChange(value: String) {
        _uiState.update { it.copy(tags = value) }
    }

    fun onSelectCategory(id: Long?) {
        _uiState.update { it.copy(categoryId = id) }
    }

    fun clear() {
        _uiState.value = EditorUiState(
            type = type,
            categories = _uiState.value.categories
        )
    }

    /** Demo save: the UI confirms; persisting arrives with the creation phase. */
    fun onSave() {
        // Intentionally empty in Phase 2.
    }
}

/**
 * Specialized editor for one entry type. Fields adapt to the type; saving
 * validates the title and confirms with a snackbar (persistence arrives in
 * the creation phase, as the inline banner explains).
 */
@Composable
fun EntryEditorScreen(
    type: EntryType,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val container = LocalAppContainer.current
    val viewModel: EntryEditorViewModel = viewModel(key = "editor_${type.name}") {
        EntryEditorViewModel(type, container.taxonomyRepository)
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val titleRequiredMessage = stringResource(R.string.add_editor_title_required)
    val savedMessage = stringResource(R.string.add_editor_saved)

    Box(modifier = modifier.fillMaxSize().navigationBarsPadding()) {
        Column(Modifier.fillMaxSize()) {
            MEJTopBar(
                title = stringResource(
                    R.string.add_editor_new,
                    stringResource(type.labelRes())
                ),
                onBack = onBack,
                actions = {
                    TextButton(onClick = viewModel::clear) {
                        Text(stringResource(R.string.add_action_clear))
                    }
                }
            )
            Box(Modifier.weight(1f)) {
                EditorContent(
                    type = type,
                    state = state,
                    onTitleChange = viewModel::onTitleChange,
                    onFieldAChange = viewModel::onFieldAChange,
                    onFieldBChange = viewModel::onFieldBChange,
                    onPhoneticChange = viewModel::onPhoneticChange,
                    onSelectPartOfSpeech = viewModel::onSelectPartOfSpeech,
                    onSynonymsChange = viewModel::onSynonymsChange,
                    onNotesChange = viewModel::onNotesChange,
                    onSourceUrlChange = viewModel::onSourceUrlChange,
                    onTagsChange = viewModel::onTagsChange,
                    onSelectCategory = viewModel::onSelectCategory
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                MEJButton(
                    text = stringResource(R.string.action_save),
                    onClick = {
                        if (state.title.isBlank()) {
                            scope.launch { snackbarHostState.showSnackbar(titleRequiredMessage) }
                        } else {
                            viewModel.onSave()
                            scope.launch { snackbarHostState.showSnackbar(savedMessage) }
                        }
                    },
                    variant = MEJButtonVariant.FILLED,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Spacing.lg)
                )
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = Spacing.xxl)
        )
    }
}

@Composable
private fun EditorContent(
    type: EntryType,
    state: EditorUiState,
    onTitleChange: (String) -> Unit,
    onFieldAChange: (String) -> Unit,
    onFieldBChange: (String) -> Unit,
    onPhoneticChange: (String) -> Unit,
    onSelectPartOfSpeech: (String?) -> Unit,
    onSynonymsChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onSourceUrlChange: (String) -> Unit,
    onTagsChange: (String) -> Unit,
    onSelectCategory: (Long?) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        item { MEJInfoBanner(stringResource(R.string.add_editor_banner)) }
        item {
            MEJTextField(
                value = state.title,
                onValueChange = onTitleChange,
                label = stringResource(R.string.add_field_title),
                placeholder = stringResource(R.string.add_field_title_hint)
            )
        }
        if (type == EntryType.VOCABULARY) {
            item {
                MEJTextField(
                    value = state.phonetic,
                    onValueChange = onPhoneticChange,
                    label = stringResource(R.string.add_field_phonetic)
                )
            }
            item {
                PartOfSpeechChips(
                    selected = state.partOfSpeech,
                    onSelect = onSelectPartOfSpeech
                )
            }
        }
        item {
            MEJTextField(
                value = state.fieldA,
                onValueChange = onFieldAChange,
                label = stringResource(fieldALabel(type)),
                singleLine = false
            )
        }
        val fieldBRes = fieldBLabel(type)
        if (fieldBRes != null) {
            item {
                MEJTextField(
                    value = state.fieldB,
                    onValueChange = onFieldBChange,
                    label = stringResource(fieldBRes),
                    singleLine = false
                )
            }
        }
        if (type == EntryType.VOCABULARY) {
            item {
                MEJTextField(
                    value = state.synonyms,
                    onValueChange = onSynonymsChange,
                    label = stringResource(R.string.add_field_synonyms),
                    placeholder = stringResource(R.string.add_field_synonyms_hint)
                )
            }
        }
        if (type == EntryType.ARTICLE) {
            item {
                MEJTextField(
                    value = state.sourceUrl,
                    onValueChange = onSourceUrlChange,
                    label = stringResource(R.string.add_field_source)
                )
            }
        }
        item {
            MEJTextField(
                value = state.notes,
                onValueChange = onNotesChange,
                label = stringResource(R.string.add_field_notes),
                singleLine = false
            )
        }
        item {
            MEJTextField(
                value = state.tags,
                onValueChange = onTagsChange,
                label = stringResource(R.string.add_field_tags),
                placeholder = stringResource(R.string.add_field_tags_hint)
            )
        }
        item {
            CategoryChips(
                selectedCategoryId = state.categoryId,
                categories = state.categories,
                onSelect = onSelectCategory
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PartOfSpeechChips(
    selected: String?,
    onSelect: (String?) -> Unit
) {
    val options = listOf(
        R.string.add_pos_noun,
        R.string.add_pos_verb,
        R.string.add_pos_adjective,
        R.string.add_pos_adverb,
        R.string.add_pos_phrase,
        R.string.add_pos_idiom
    )
    Column {
        Text(
            stringResource(R.string.add_field_part_of_speech),
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(Modifier.height(Spacing.sm))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            options.forEach { optionRes ->
                val label = stringResource(optionRes)
                MEJChip(
                    text = label,
                    selected = selected == label,
                    onClick = { onSelect(if (selected == label) null else label) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryChips(
    selectedCategoryId: Long?,
    categories: List<Category>,
    onSelect: (Long?) -> Unit
) {
    Column {
        Text(
            stringResource(R.string.add_field_category),
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(Modifier.height(Spacing.sm))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            MEJChip(
                text = stringResource(R.string.add_field_no_category),
                selected = selectedCategoryId == null,
                onClick = { onSelect(null) }
            )
            categories.forEach { category ->
                MEJChip(
                    text = category.name,
                    selected = selectedCategoryId == category.id,
                    onClick = { onSelect(category.id) }
                )
            }
        }
    }
}

@StringRes
private fun fieldALabel(type: EntryType): Int = when (type) {
    EntryType.VOCABULARY -> R.string.add_field_definition
    EntryType.GRAMMAR -> R.string.add_field_rule
    EntryType.NOTE -> R.string.add_field_content
    EntryType.ARTICLE -> R.string.add_field_takeaways
    EntryType.FACT -> R.string.add_field_content
    EntryType.HISTORY -> R.string.add_field_origin
    EntryType.DISCOVERY -> R.string.add_field_found_where
    EntryType.OTHER -> R.string.add_field_content
}

@StringRes
private fun fieldBLabel(type: EntryType): Int? = when (type) {
    EntryType.VOCABULARY -> R.string.add_field_example
    EntryType.GRAMMAR -> R.string.add_field_examples
    EntryType.FACT -> R.string.add_field_why
    EntryType.DISCOVERY -> R.string.add_field_surprise
    else -> null
}
