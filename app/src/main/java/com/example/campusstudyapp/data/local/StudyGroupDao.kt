package com.example.campusstudyapp.data.local
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyGroupDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: StudyGroupEntity)
    @Update
    suspend fun updateGroup(group: StudyGroupEntity)
    @Delete
    suspend fun deleteGroup(group: StudyGroupEntity)
    @Query("SELECT * FROM study_groups ORDER BY id DESC")
    fun getAllGroups(): Flow<List<StudyGroupEntity>>
}
