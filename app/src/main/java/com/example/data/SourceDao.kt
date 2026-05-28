package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SourceDao {
    @Query("SELECT * FROM emf_sources")
    fun getAllSources(): Flow<List<EmfSource>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSource(source: EmfSource)

    @Query("DELETE FROM emf_sources WHERE id = :id")
    suspend fun deleteSourceById(id: String)
}
