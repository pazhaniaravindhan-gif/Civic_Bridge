package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.MilestoneStatus

@Entity(tableName = "milestones")
data class MilestoneEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val title: String,
    val description: String,
    val orderIndex: Int,
    val targetDays: Int = 15,
    val status: MilestoneStatus = MilestoneStatus.NOT_STARTED,
    val deliverableUrl: String = "",
    val verificationNotes: String = "",
    val completedAt: Long? = null,
    val isDemoData: Boolean = false
)
