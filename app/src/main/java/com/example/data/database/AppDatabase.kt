package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.dao.AiAuditLogDao
import com.example.data.dao.ChallengeDao
import com.example.data.dao.CommentDao
import com.example.data.dao.MilestoneDao
import com.example.data.dao.NotificationDao
import com.example.data.dao.ProjectDao
import com.example.data.dao.UniversityDao
import com.example.data.dao.UserDao
import com.example.data.entity.AiAuditLogEntity
import com.example.data.entity.ChallengeEntity
import com.example.data.entity.CommentEntity
import com.example.data.entity.MilestoneEntity
import com.example.data.entity.NotificationEntity
import com.example.data.entity.ProjectEntity
import com.example.data.entity.UniversityProfileEntity
import com.example.data.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        ChallengeEntity::class,
        UniversityProfileEntity::class,
        ProjectEntity::class,
        MilestoneEntity::class,
        NotificationEntity::class,
        AiAuditLogEntity::class,
        CommentEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun universityDao(): UniversityDao
    abstract fun projectDao(): ProjectDao
    abstract fun milestoneDao(): MilestoneDao
    abstract fun notificationDao(): NotificationDao
    abstract fun aiAuditLogDao(): AiAuditLogDao
    abstract fun commentDao(): CommentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "jharkhand_innovates.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
