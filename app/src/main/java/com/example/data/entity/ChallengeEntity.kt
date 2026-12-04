package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.ChallengeCategory
import com.example.data.model.ChallengeStatus
import com.example.data.model.PriorityLevel

@Entity(tableName = "challenges")
data class ChallengeEntity(
    @PrimaryKey val id: String, // e.g. "JH-AGR-2026-000101"
    val title: String,
    val description: String,
    val category: ChallengeCategory,
    val district: String, // e.g. "Gumla", "Ranchi", "Dhanbad", etc.
    val blockOrVillage: String,
    val gpsLat: Double = 23.3441,
    val gpsLng: Double = 85.3096,
    val landmark: String = "",
    val peopleAffected: Int = 500,
    val severity: PriorityLevel = PriorityLevel.HIGH,
    val urgency: PriorityLevel = PriorityLevel.HIGH,
    val spread: String = "Community Wide", // e.g. "Single Village", "Gram Panchayat", "Block Level", "District Level"
    val priorityScore: Int = 78, // 0 to 100
    val calculatedPriority: PriorityLevel = PriorityLevel.HIGH,
    val formulaVersion: String = "v1.2-jh-gov",
    val status: ChallengeStatus = ChallengeStatus.REPORTED,
    val citizenId: String,
    val citizenName: String,
    val citizenPhone: String = "",
    val assignedUniversityId: String = "",
    val assignedUniversityName: String = "",
    val assignedProjectId: String = "",
    val sdgTags: String = "SDG 2: Zero Hunger, SDG 8: Decent Work", // Delimited or JSON
    val requiredDisciplines: String = "Agriculture, Biotechnology, IoT",
    val requiredTechnologies: String = "Mobile Diagnostics, AI Computer Vision, Soil Sensors",
    val aiSummary: String = "",
    val aiSuggestions: String = "", // Clearly labeled: AI-generated suggestions — expert validation required
    val isAiClassified: Boolean = false,
    val needsManualClassification: Boolean = false,
    val candidateDuplicateId: String = "",
    val duplicateSimilarity: Double = 0.0,
    val isOfflineDraft: Boolean = false,
    val isSynced: Boolean = true,
    val isDemoData: Boolean = false,
    val upvotesCount: Int = 0,
    val photoUris: String = "", // Comma-separated or local file path
    val estimatedBudget: Double = 0.0,
    val budgetBreakdown: String = "",
    val isBudgetApproved: Boolean = false,
    val budgetEstimatedByFaculty: String = "",
    val budgetCalculatedAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
