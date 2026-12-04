package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.ChallengeCategory
import com.example.data.model.ProjectStatus

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String, // e.g. "PRJ-2026-001"
    val challengeId: String,
    val challengeTitle: String,
    val challengeCategory: ChallengeCategory,
    val universityId: String,
    val universityName: String,
    val title: String,
    val summary: String,
    val status: ProjectStatus = ProjectStatus.IN_PROGRESS,
    val facultyMentorName: String = "",
    val studentLeadName: String = "",
    val teamMembers: String = "", // Comma-separated student names & depts
    val teamMembersCount: Int = 4,
    val progressPercentage: Int = 25, // 0 to 100
    val startDate: Long = System.currentTimeMillis(),
    val targetCompletionDate: Long = System.currentTimeMillis() + (90L * 24 * 60 * 60 * 1000),
    val repoOrDocUrl: String = "",
    val directBeneficiaries: Int = 0,
    val impactSummary: String = "",
    val budgetAllocated: Double = 150000.0,
    val budgetSpent: Double = 35000.0,
    val budgetBreakdown: String = "",
    val fundingSource: String = "Jharkhand State Innovation & R&D Fund",
    val isDemoData: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
