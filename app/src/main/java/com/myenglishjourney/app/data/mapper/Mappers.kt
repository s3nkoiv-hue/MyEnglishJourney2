package com.myenglishjourney.app.data.mapper

import com.myenglishjourney.app.data.local.db.entity.CategoryEntity
import com.myenglishjourney.app.data.local.db.entity.CollectionEntity
import com.myenglishjourney.app.data.local.db.entity.DictionaryCacheEntity
import com.myenglishjourney.app.data.local.db.entity.EntryEntity
import com.myenglishjourney.app.data.local.db.entity.EntryRelationEntity
import com.myenglishjourney.app.data.local.db.entity.EntryVocabularyEntity
import com.myenglishjourney.app.data.local.db.entity.LearningSessionEntity
import com.myenglishjourney.app.data.local.db.entity.TagEntity
import com.myenglishjourney.app.data.local.db.relation.EntryOverview
import com.myenglishjourney.app.data.local.db.relation.EntryWithDetails
import com.myenglishjourney.app.domain.model.Category
import com.myenglishjourney.app.domain.model.DictionaryLookup
import com.myenglishjourney.app.domain.model.Entry
import com.myenglishjourney.app.domain.model.EntryRelation
import com.myenglishjourney.app.domain.model.KnowledgeCollection
import com.myenglishjourney.app.domain.model.LearningSession
import com.myenglishjourney.app.domain.model.Tag
import com.myenglishjourney.app.domain.model.VocabularyDetails

private fun parseSynonyms(raw: String?): List<String> =
    raw?.split(',')
        ?.map { it.trim() }
        ?.filter { it.isNotEmpty() }
        ?: emptyList()

fun EntryOverview.toDomain(): Entry = Entry(
    id = entry.id,
    title = entry.title,
    type = entry.entryType,
    categoryId = entry.categoryId,
    categoryName = category?.name,
    notes = entry.notes,
    sourceUrl = entry.sourceUrl,
    isFavorite = entry.isFavorite,
    createdAt = entry.createdAt,
    updatedAt = entry.updatedAt,
    lastViewedAt = entry.lastViewedAt
)

/** Bare entry projection used for collection contents (no category join). */
fun EntryEntity.toDomainEntry(): Entry = Entry(
    id = id,
    title = title,
    type = entryType,
    categoryId = categoryId,
    notes = notes,
    sourceUrl = sourceUrl,
    isFavorite = isFavorite,
    createdAt = createdAt,
    updatedAt = updatedAt,
    lastViewedAt = lastViewedAt
)

fun EntryWithDetails.toDomain(): Entry = Entry(
    id = entry.id,
    title = entry.title,
    type = entry.entryType,
    categoryId = entry.categoryId,
    categoryName = category?.name,
    notes = entry.notes,
    sourceUrl = entry.sourceUrl,
    isFavorite = entry.isFavorite,
    isBookmarked = bookmark != null,
    createdAt = entry.createdAt,
    updatedAt = entry.updatedAt,
    lastViewedAt = entry.lastViewedAt,
    tags = tags.map { it.toDomain() },
    vocabulary = vocabulary?.toDomain(),
    reviewStatus = reviewStatus?.status
)

fun EntryVocabularyEntity.toDomain(): VocabularyDetails = VocabularyDetails(
    word = word,
    phonetic = phonetic,
    partOfSpeech = partOfSpeech,
    definition = definition,
    example = example,
    synonyms = parseSynonyms(synonyms)
)

fun VocabularyDetails.toEntity(entryId: Long): EntryVocabularyEntity = EntryVocabularyEntity(
    entryId = entryId,
    word = word,
    phonetic = phonetic,
    partOfSpeech = partOfSpeech,
    definition = definition,
    example = example,
    synonyms = synonyms.takeIf { it.isNotEmpty() }?.joinToString(", ")
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    description = description,
    colorArgb = colorArgb,
    iconKey = iconKey,
    sortOrder = sortOrder
)

fun TagEntity.toDomain(): Tag = Tag(id = id, name = name)

fun CollectionEntity.toDomain(): KnowledgeCollection = KnowledgeCollection(
    id = id,
    name = name,
    description = description,
    sortOrder = sortOrder
)

fun LearningSessionEntity.toDomain(): LearningSession = LearningSession(
    id = id,
    title = title,
    kind = kind,
    startedAt = startedAt,
    endedAt = endedAt,
    durationMinutes = durationMinutes,
    notes = notes
)

fun DictionaryCacheEntity.toDomain(): DictionaryLookup = DictionaryLookup(
    word = word,
    phonetic = phonetic,
    partOfSpeech = partOfSpeech,
    definition = definition,
    example = example,
    source = source
)

fun EntryRelationEntity.toDomain(): EntryRelation = EntryRelation(
    id = id,
    fromEntryId = fromEntryId,
    toEntryId = toEntryId,
    kind = kind,
    note = note,
    createdAt = createdAt
)
