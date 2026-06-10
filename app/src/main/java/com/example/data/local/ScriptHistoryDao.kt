package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.ScriptHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface ScriptHistoryDao {
    @Query("SELECT * FROM script_history ORDER BY timestamp DESC")
    fun getAllHistoryFlow(): Flow<List<ScriptHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScript(script: ScriptHistory): Long

    @Query("DELETE FROM script_history WHERE id = :id")
    suspend fun deleteScriptById(id: Int)

    @Query("DELETE FROM script_history")
    suspend fun clearAllHistory()
}
