package com.myenglishjourney.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.myenglishjourney.app.data.local.db.entity.DictionaryCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DictionaryCacheDao {

    @Query("SELECT * FROM dictionary_cache WHERE word = :word AND language = :language LIMIT 1")
    fun observeLookup(word: String, language: String = "en"): Flow<DictionaryCacheEntity?>

    @Query("SELECT * FROM dictionary_cache WHERE word = :word AND language = :language LIMIT 1")
    suspend fun getLookup(word: String, language: String = "en"): DictionaryCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: DictionaryCacheEntity)

    @Query("DELETE FROM dictionary_cache")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM dictionary_cache")
    fun observeCount(): Flow<Int>
}
