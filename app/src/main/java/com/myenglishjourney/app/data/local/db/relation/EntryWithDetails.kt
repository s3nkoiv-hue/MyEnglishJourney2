package com.myenglishjourney.app.data.local.db.relation

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.myenglishjourney.app.data.local.db.entity.BookmarkEntity
import com.myenglishjourney.app.data.local.db.entity.CategoryEntity
import com.myenglishjourney.app.data.local.db.entity.EntryEntity
import com.myenglishjourney.app.data.local.db.entity.EntryTagCrossRef
import com.myenglishjourney.app.data.local.db.entity.EntryVocabularyEntity
import com.myenglishjourney.app.data.local.db.entity.FieldValueEntity
import com.myenglishjourney.app.data.local.db.entity.ReviewStatusEntity
import com.myenglishjourney.app.data.local.db.entity.TagEntity

/** Full entry aggregate for the details view. */
data class EntryWithDetails(
    @Embedded val entry: EntryEntity,
    @Relation(parentColumn = "categoryId", entityColumn = "id")
    val category: CategoryEntity?,
    @Relation(parentColumn = "id", entityColumn = "entryId")
    val vocabulary: EntryVocabularyEntity?,
    @Relation(parentColumn = "id", entityColumn = "entryId")
    val fieldValues: List<FieldValueEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = EntryTagCrossRef::class,
            parentColumn = "entryId",
            entityColumn = "tagId"
        )
    )
    val tags: List<TagEntity>,
    @Relation(parentColumn = "id", entityColumn = "entryId")
    val bookmark: BookmarkEntity?,
    @Relation(parentColumn = "id", entityColumn = "entryId")
    val reviewStatus: ReviewStatusEntity?
)
