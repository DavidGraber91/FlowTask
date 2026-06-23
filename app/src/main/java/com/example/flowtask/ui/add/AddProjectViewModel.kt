package com.example.flowtask.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flowtask.data.FlowTaskRepository
import com.example.flowtask.data.database.entities.MasterTask
import com.example.flowtask.data.database.entities.Project
import com.example.flowtask.data.database.entities.ProjectHistory
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AddProjectViewModel(private val repository: FlowTaskRepository) : ViewModel() {

    // מחזיק את כל המשימות הראשיות כדי שנוכל להציג אותן לבחירה
    val masterTasks: StateFlow<List<MasterTask>> = repository.allMasterTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // פונקציית הקסם: מקבלת את כל הנתונים ויוצרת את הפרויקט וההיסטוריה הראשונית בטרנזקציה אחת
    // היא מחזירה את ה-ID של הפרויקט החדש
    suspend fun createProject(projectName: String, generalNote: String?, firstTaskId: Long, firstTaskNote: String?): Long {
        // 1. צור את הפרויקט
        val newProject = Project(name = projectName, generalNote = generalNote)
        val newProjectId = repository.insertProject(newProject)

        // 2. צור את רשומת ההיסטוריה הראשונה שלו
        val firstHistoryEntry = ProjectHistory(
            projectId = newProjectId,
            taskId = firstTaskId,
            specificNote = firstTaskNote
        )
        repository.insertHistoryEntry(firstHistoryEntry)

        return newProjectId
    }
}