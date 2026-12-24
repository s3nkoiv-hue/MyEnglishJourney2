package com.myenglishjourney.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.myenglishjourney.app.data.local.db.entity.FieldDefinitionEntity
import com.myenglishjourney.app.data.local.db.entity.FieldValueEntity
import com.myenglishjourney.app.domain.model.EntryType
import kotlinx.coroutines.flow.Flow

/** Custom field templates and their per-entry values. Templates UI arrives in a later phase. */
@Dao
interface FieldTemplateDao {

    @Query("SELECT * FROM field_definitions ORDER BY sortOrder, name")
    fun observeAllDefinitions(): Flow<List<FieldDefinitionEntity>>

    @Query("SELECT * FROM field_definitions WHERE entryType = :entryType OR entryType IS NULL ORDER BY sortOrder, name")
    fun observeDefinitionsForType(entryType: EntryType): Flow<List<FieldDefinitionEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDefinition(definition: FieldDefinitionEntity): Long

    @Update
    suspend fun updateDefinition(definition: FieldDefinitionEntity)

    @Query("DELETE FROM field_definitions WHERE id = :definitionId")
    suspend fun deleteDefinition(definitionId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertValue(value: FieldValueEntity)

    @Query("DELETE FROM field_values WHERE entryId = :entryId AND definitionId = :definitionId")
    suspend fun deleteValue(entryId: Long, definitionId: Long)

    @Query("SELECT * FROM field_values WHERE entryId = :entryId")
    fun observeValuesForEntry(entryId: Long): Flow<List<FieldValueEntity>>
}
