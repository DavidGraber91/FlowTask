// קובץ: ProjectDetailsViewModel.kt
package com.example.flowtask.ui.details

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.flowtask.data.FlowTaskRepository
import com.example.flowtask.data.database.dao.HistoryWithTaskName
import com.example.flowtask.data.database.entities.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.collections.getOrNull

class ProjectDetailsViewModel(
    private val repository: FlowTaskRepository,
    private val projectId: Long
) : ViewModel() {

    // --- StateFlows ציבוריים שה-UI יאזין להם ---

    val project: StateFlow<Project?> = repository.getProjectById(projectId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // LiveData שמספק את רשימת המשימות הראשית לדיאלוג
    val allMasterTasksForDialog: LiveData<List<MasterTask>> = repository.allMasterTasks.asLiveData()

    private val _projectHistory = repository.getProjectHistory(projectId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _historyIndex = MutableStateFlow(0)
    val historyIndex: StateFlow<Int> = _historyIndex

    val currentTaskDetails = combine(_projectHistory, _historyIndex) { history, index ->
        history.getOrNull(index)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // --- פונקציות פעולה (Actions) שה-UI יקרא להן ---

    fun updateSpecificNote(note: String) {
        viewModelScope.launch {
            val currentHistoryEntry = currentTaskDetails.value ?: return@launch
            if (currentHistoryEntry.specificNote == note) return@launch

            val historyToUpdate = ProjectHistory(
                historyId = currentHistoryEntry.historyId,
                projectId = currentHistoryEntry.projectId,
                taskId = currentHistoryEntry.taskId,
                specificNote = note,
                timestamp = currentHistoryEntry.timestamp
            )
            repository.insertHistoryEntry(historyToUpdate)
        }
    }

    fun completeCurrentTaskAndSetNext(nextTaskId: Long, specificNote: String?) {
        viewModelScope.launch {
            val newHistoryEntry = ProjectHistory(
                projectId = projectId,
                taskId = nextTaskId,
                specificNote = specificNote
            )
            repository.insertHistoryEntry(newHistoryEntry)

            _historyIndex.value = 0
        }
    }

    fun markProjectAsCompleted() {
        viewModelScope.launch {
            val currentProject = project.value ?: return@launch
            val updatedProject = currentProject.copy(status = "completed")
            repository.updateProject(updatedProject)
        }
    }

    fun updateProjectDetails(newName: String, newGeneralNote: String?) {
        viewModelScope.launch {
            val currentProject = project.value ?: return@launch
            val updatedProject = currentProject.copy(name = newName, generalNote = newGeneralNote)
            repository.updateProject(updatedProject)
        }
    }

    fun deleteProject() {
        viewModelScope.launch {
            project.value?.let {
                repository.deleteProject(it)
            }
        }
    }

    fun navigateHistoryBack() {
        val historySize = _projectHistory.value.size
        // אם יש היסטוריה ואנחנו לא במשימה הכי ישנה
        if (historySize > 0 && _historyIndex.value < historySize - 1) {
            _historyIndex.value++
        }

    }

    /**
     * מנווט משימה אחת קדימה בהיסטוריה (למשימה חדשה יותר).
     */
    fun navigateHistoryForward() {
        // אם אנחנו לא במשימה הנוכחית (הכי חדשה)
        if (_historyIndex.value > 0) {
            _historyIndex.value--
        }
    }

    fun resetToCurrentTask() {
        _historyIndex.value = 0
    }
}