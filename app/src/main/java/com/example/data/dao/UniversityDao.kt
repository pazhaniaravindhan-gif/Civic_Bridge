package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.UniversityProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UniversityDao {
    @Query("SELECT * FROM universities ORDER BY name ASC")
    fun getAllUniversities(): Flow<List<UniversityProfileEntity>>

    @Query("SELECT * FROM universities ORDER BY name ASC")
    suspend fun getAllUniversitiesList(): List<UniversityProfileEntity>

    @Query("SELECT * FROM universities WHERE id = :id LIMIT 1")
    suspend fun getUniversityById(id: String): UniversityProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(university: UniversityProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(universities: List<UniversityProfileEntity>)

    @Update
    suspend fun update(university: UniversityProfileEntity)
}
