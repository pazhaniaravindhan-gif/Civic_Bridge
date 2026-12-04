package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "universities")
data class UniversityProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val code: String, // e.g. "BITM", "BAU", "IITISM", "NITJSR"
    val district: String,
    val address: String,
    val departments: String, // e.g. "Computer Science, Agriculture, Mechanical Engineering, Biotechnology"
    val keyExpertise: String, // e.g. "IoT, Sensor Networks, Crop Disease Diagnosis, Solar Microgrids, Water Purification"
    val activeProjectsCount: Int = 0,
    val completedSolutionsCount: Int = 0,
    val totalStudentsCount: Int = 1200,
    val totalFacultyCount: Int = 85,
    val contactEmail: String = "",
    val websiteUrl: String = "",
    val isDemoData: Boolean = false
)
