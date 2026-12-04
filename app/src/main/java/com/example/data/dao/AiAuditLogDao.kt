package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.entity.AiAuditLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AiAuditLogDao {
    @Query("SELECT * FROM ai_audit_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<AiAuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: AiAuditLogEntity)
}
