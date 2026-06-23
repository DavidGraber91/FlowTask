package com.example.flowtask.ui.managetasks

import androidx.lifecycle.*
import com.example.flowtask.data.FlowTaskRepository
import com.example.flowtask.data.database.entities.MasterTask
import kotlinx.coroutines.launch

class ManageTasksViewModel(private val repository: FlowTaskRepository) : ViewModel() {
    val masterTasks = repository.allMasterTasks.asLiveData()

    fun insertMasterTask(taskName: String) = viewModelScope.launch {
        repository.insertMasterTask(taskName)
    }

    fun deleteMasterTask(masterTask: MasterTask): LiveData<Boolean> {
        val result = MutableLiveData<Boolean>()
        viewModelScope.launch {
            if (repository.isMasterTaskInUse(masterTask.taskId)) {
                // המשימה בשימוש, לא ניתן למחוק
                result.postValue(false)
            } else {
                // המשימה לא בשימוש, אפשר למחוק
                repository.deleteMasterTask(masterTask)
                result.postValue(true)
            }
        }
        return result
    }
}