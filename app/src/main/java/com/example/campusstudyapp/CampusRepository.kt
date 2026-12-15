package com.example.campusstudyapp
import com.example.campusstudyapp.data.local.*
import kotlinx.coroutines.flow.Flow

class CampusRepository(private val taskDao: TaskDao, private val studyGroupDao: StudyGroupDao) {
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()
    val allGroups: Flow<List<StudyGroupEntity>> = studyGroupDao.getAllGroups()
    suspend fun insertTask(task: TaskEntity) = taskDao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = taskDao.updateTask(task)
    suspend fun deleteTask(task: TaskEntity) = taskDao.deleteTask(task)
    suspend fun insertGroup(group: StudyGroupEntity) = studyGroupDao.insertGroup(group)
    suspend fun updateGroup(group: StudyGroupEntity) = studyGroupDao.updateGroup(group)
    suspend fun deleteGroup(group: StudyGroupEntity) = studyGroupDao.deleteGroup(group)
}
