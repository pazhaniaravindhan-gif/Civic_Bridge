package com.example.data.database

import androidx.room.TypeConverter
import com.example.data.model.AppLanguage
import com.example.data.model.ChallengeCategory
import com.example.data.model.ChallengeStatus
import com.example.data.model.MilestoneStatus
import com.example.data.model.NotificationType
import com.example.data.model.PriorityLevel
import com.example.data.model.ProjectStatus
import com.example.data.model.Role
import com.example.data.model.VerificationStatus

class Converters {
    @TypeConverter
    fun fromRole(role: Role?): String? = role?.name

    @TypeConverter
    fun toRole(value: String?): Role? = value?.let { enumValueOf<Role>(it) }

    @TypeConverter
    fun fromChallengeCategory(category: ChallengeCategory?): String? = category?.name

    @TypeConverter
    fun toChallengeCategory(value: String?): ChallengeCategory? = value?.let { enumValueOf<ChallengeCategory>(it) }

    @TypeConverter
    fun fromChallengeStatus(status: ChallengeStatus?): String? = status?.name

    @TypeConverter
    fun toChallengeStatus(value: String?): ChallengeStatus? = value?.let { enumValueOf<ChallengeStatus>(it) }

    @TypeConverter
    fun fromPriorityLevel(priority: PriorityLevel?): String? = priority?.name

    @TypeConverter
    fun toPriorityLevel(value: String?): PriorityLevel? = value?.let { enumValueOf<PriorityLevel>(it) }

    @TypeConverter
    fun fromProjectStatus(status: ProjectStatus?): String? = status?.name

    @TypeConverter
    fun toProjectStatus(value: String?): ProjectStatus? = value?.let { enumValueOf<ProjectStatus>(it) }

    @TypeConverter
    fun fromMilestoneStatus(status: MilestoneStatus?): String? = status?.name

    @TypeConverter
    fun toMilestoneStatus(value: String?): MilestoneStatus? = value?.let { enumValueOf<MilestoneStatus>(it) }

    @TypeConverter
    fun fromNotificationType(type: NotificationType?): String? = type?.name

    @TypeConverter
    fun toNotificationType(value: String?): NotificationType? = value?.let { enumValueOf<NotificationType>(it) }

    @TypeConverter
    fun fromVerificationStatus(status: VerificationStatus?): String? = status?.name

    @TypeConverter
    fun toVerificationStatus(value: String?): VerificationStatus? = value?.let { enumValueOf<VerificationStatus>(it) }

    @TypeConverter
    fun fromAppLanguage(language: AppLanguage?): String? = language?.name

    @TypeConverter
    fun toAppLanguage(value: String?): AppLanguage? = value?.let { enumValueOf<AppLanguage>(it) }
}
