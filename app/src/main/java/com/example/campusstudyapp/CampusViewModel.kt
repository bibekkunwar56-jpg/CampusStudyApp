package com.example.campusstudyapp
import android.app.Application
import androidx.lifecycle.*
import com.example.campusstudyapp.data.local.*
import kotlinx.coroutines.launch

class CampusViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppDatabase.getDatabase(application).let { CampusRepository(it.taskDao(), it.studyGroupDao()) }
    val allTasks = repository.allTasks.asLiveData()
    val allGroups = repository.allGroups.asLiveData()
    fun insertTask(task: TaskEntity) = viewModelScope.launch { repository.insertTask(task) }
    fun updateTask(task: TaskEntity) = viewModelScope.launch { repository.updateTask(task) }
    fun deleteTask(task: TaskEntity) = viewModelScope.launch { repository.deleteTask(task) }
    fun insertGroup(group: StudyGroupEntity) = viewModelScope.launch { repository.insertGroup(group) }
    fun updateGroup(group: StudyGroupEntity) = viewModelScope.launch { repository.updateGroup(group) }
    fun deleteGroup(group: StudyGroupEntity) = viewModelScope.launch { repository.deleteGroup(group) }
}
