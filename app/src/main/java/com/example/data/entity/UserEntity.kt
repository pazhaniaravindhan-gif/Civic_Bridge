package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.AppLanguage
import com.example.data.model.Role
import com.example.data.model.VerificationStatus

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: Role,
    val organizationName: String = "",
    val district: String = "Ranchi",
    val block: String = "Sadar",
    val designation: String = "",
    val avatarUrl: String = "",
    val verificationStatus: VerificationStatus = VerificationStatus.VERIFIED,
    val preferredLanguage: AppLanguage = AppLanguage.ENGLISH,
    val consentGivenAt: Long = System.currentTimeMillis(),
    val isDemoData: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
