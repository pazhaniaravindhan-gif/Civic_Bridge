package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    fun getProjectByIdFlow(id: String): Flow<ProjectEntity?>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getProjectById(id: String): ProjectEntity?

    @Query("SELECT * FROM projects WHERE universityId = :universityId ORDER BY updatedAt DESC")
    fun getProjectsByUniversity(universityId: String): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE challengeId = :challengeId LIMIT 1")
    suspend fun getProjectByChallengeId(challengeId: String): ProjectEntity?

    @Query("SELECT COUNT(*) FROM projects WHERE status = 'IN_PROGRESS' OR status = 'TEAM_FORMATION'")
    fun getActiveProjectsCount(): Flow<Int>

    @Query("SELECT SUM(directBeneficiaries) FROM projects")
    fun getTotalBeneficiaries(): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(project: ProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(projects: List<ProjectEntity>)

    @Update
    suspend fun update(project: ProjectEntity)
}
