package com.myenglishjourney.app.domain.model

/** Kind of a custom field on an entry template. */
enum class FieldKind { TEXT, LONG_TEXT, NUMBER, DATE, SELECT }

/** A custom field definition attached to an entry type (or shared across all types). */
data class FieldDefinition(
    val id: Long,
    val entryType: EntryType? = null,
    val name: String,
    val kind: FieldKind,
    val options: List<String> = emptyList(),
    val isRequired: Boolean = false,
    val sortOrder: Int = 0
)

/** The value of a custom field on a concrete entry. */
data class FieldValue(
    val entryId: Long,
    val definitionId: Long,
    val value: String
)
