package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.ChallengeEntity
import com.example.data.model.ChallengeCategory
import com.example.data.model.ChallengeStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenges WHERE isOfflineDraft = 0 ORDER BY createdAt DESC")
    fun getAllActiveChallenges(): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenges WHERE id = :id LIMIT 1")
    fun getChallengeByIdFlow(id: String): Flow<ChallengeEntity?>

    @Query("SELECT * FROM challenges WHERE id = :id LIMIT 1")
    suspend fun getChallengeById(id: String): ChallengeEntity?

    @Query("SELECT * FROM challenges WHERE citizenId = :citizenId ORDER BY createdAt DESC")
    fun getMyChallengesFlow(citizenId: String): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenges WHERE isOfflineDraft = 1 ORDER BY createdAt DESC")
    fun getOfflineDraftsFlow(): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenges WHERE isOfflineDraft = 1")
    suspend fun getOfflineDrafts(): List<ChallengeEntity>

    @Query("SELECT * FROM challenges WHERE status IN ('REPORTED', 'UNDER_REVIEW') AND isOfflineDraft = 0 ORDER BY priorityScore DESC, createdAt DESC")
    fun getPendingModerationFlow(): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenges WHERE district = :district AND isOfflineDraft = 0")
    suspend fun getChallengesByDistrict(district: String): List<ChallengeEntity>

    @Query("SELECT * FROM challenges WHERE isOfflineDraft = 0")
    suspend fun getAllActiveChallengesList(): List<ChallengeEntity>

    @Query("SELECT COUNT(*) FROM challenges WHERE isOfflineDraft = 0")
    fun getTotalChallengesCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM challenges WHERE isOfflineDraft = 1")
    fun getOfflineDraftsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM challenges WHERE status = 'IMPACT_VERIFIED' OR status = 'IMPLEMENTED'")
    fun getSolvedChallengesCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(challenge: ChallengeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(challenges: List<ChallengeEntity>)

    @Update
    suspend fun update(challenge: ChallengeEntity)

    @Delete
    suspend fun delete(challenge: ChallengeEntity)

    @Query("DELETE FROM challenges WHERE isDemoData = 1")
    suspend fun purgeDemoData()
}
