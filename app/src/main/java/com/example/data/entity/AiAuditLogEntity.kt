package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ai_audit_logs")
data class AiAuditLogEntity(
    @PrimaryKey val id: String,
    val challengeId: String,
    val action: String, // e.g. "CLASSIFICATION_AND_SUMMARY", "DUPLICATE_CHECK", "SOLUTION_GENERATION"
    val modelName: String, // e.g. "gemini-3.5-flash" or "Rule-based Fallback Classifier"
    val latencyMs: Long,
    val wasFallbackUsed: Boolean,
    val inputSummary: String,
    val outputSummary: String,
    val timestamp: Long = System.currentTimeMillis()
)
