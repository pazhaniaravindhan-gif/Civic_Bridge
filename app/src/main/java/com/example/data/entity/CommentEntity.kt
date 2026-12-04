package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.Role

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val challengeId: String,
    val authorId: String,
    val authorName: String,
    val authorRole: Role,
    val authorOrg: String = "",
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)
