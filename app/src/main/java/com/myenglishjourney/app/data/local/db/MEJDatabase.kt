package com.myenglishjourney.app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.myenglishjourney.app.data.local.db.dao.DictionaryCacheDao
import com.myenglishjourney.app.data.local.db.dao.EntryDao
import com.myenglishjourney.app.data.local.db.dao.FieldTemplateDao
import com.myenglishjourney.app.data.local.db.dao.LearningSessionDao
import com.myenglishjourney.app.data.local.db.dao.TaxonomyDao
import com.myenglishjourney.app.data.local.db.entity.BookmarkEntity
import com.myenglishjourney.app.data.local.db.entity.CategoryEntity
import com.myenglishjourney.app.data.local.db.entity.CollectionEntity
import com.myenglishjourney.app.data.local.db.entity.CollectionEntryCrossRef
import com.myenglishjourney.app.data.local.db.entity.DictionaryCacheEntity
import com.myenglishjourney.app.data.local.db.entity.EntryEntity
import com.myenglishjourney.app.data.local.db.entity.EntryRelationEntity
import com.myenglishjourney.app.data.local.db.entity.EntryTagCrossRef
import com.myenglishjourney.app.data.local.db.entity.EntryVocabularyEntity
import com.myenglishjourney.app.data.local.db.entity.FieldDefinitionEntity
import com.myenglishjourney.app.data.local.db.entity.FieldValueEntity
import com.myenglishjourney.app.data.local.db.entity.LearningSessionEntity
import com.myenglishjourney.app.data.local.db.entity.ReviewStatusEntity
import com.myenglishjourney.app.data.local.db.entity.SessionEntryCrossRef
import com.myenglishjourney.app.data.local.db.entity.TagEntity

/**
 * Primary source of truth for all content. Schema is exported to app/schemas
 * for future migrations; there is no destructive fallback, so data is never
 * silently dropped.
 */
@Database(
    entities = [
        EntryEntity::class,
        EntryVocabularyEntity::class,
        CategoryEntity::class,
        TagEntity::class,
        EntryTagCrossRef::class,
        CollectionEntity::class,
        CollectionEntryCrossRef::class,
        FieldDefinitionEntity::class,
        FieldValueEntity::class,
        EntryRelationEntity::class,
        LearningSessionEntity::class,
        SessionEntryCrossRef::class,
        BookmarkEntity::class,
        ReviewStatusEntity::class,
        DictionaryCacheEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class MEJDatabase : RoomDatabase() {
    abstract fun entryDao(): EntryDao
    abstract fun taxonomyDao(): TaxonomyDao
    abstract fun learningSessionDao(): LearningSessionDao
    abstract fun fieldTemplateDao(): FieldTemplateDao
    abstract fun dictionaryCacheDao(): DictionaryCacheDao

    companion object {
        fun create(context: Context): MEJDatabase =
            Room.databaseBuilder(context.applicationContext, MEJDatabase::class.java, "my_english_journey.db")
                .build()
    }
}
