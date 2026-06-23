package com.example.flowtask.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flowtask.data.FlowTaskRepository
import com.example.flowtask.data.database.dao.ProjectWithCurrentTask
import com.example.flowtask.data.database.entities.MasterTask
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.example.flowtask.data.database.entities.Project
import java.util.Collections


class MainViewModel(private val repository: FlowTaskRepository) : ViewModel() {

    // ערך קבוע מיוחד לסימון טאב "הושלם"
    companion object {
        const val COMPLETED_FILTER_ID = -1L
    }


    // StateFlow שיחזיק את ה-ID של הטאב שנבחר כרגע. null משמעותו "הכל"
    private val _selectedFilterTaskId = MutableStateFlow<Long?>(null)

    // StateFlow שיחזיק את רשימת המשימות הראשיות (עבור הטאבים)
    private val _masterTasks = MutableStateFlow<List<MasterTask>>(emptyList())
    val masterTasks: StateFlow<List<MasterTask>> = _masterTasks

    // StateFlow שיחזיק את רשימת הפרויקטים שתוצג למשתמש.
    // הוא מאזין לשינויים ב- _selectedFilterTaskId ומחליף את מקור הנתונים בהתאם.
    // flatMapLatest הוא קסם - הוא מבטל את השאילתה הקודמת ומתחיל חדשה בכל פעם שהפילטר משתנה.
    val projects: StateFlow<List<ProjectWithCurrentTask>> = _selectedFilterTaskId.flatMapLatest { taskId ->
        when (taskId) {
            null -> repository.allActiveProjects // אם אין פילטר, הצג הכל
            COMPLETED_FILTER_ID -> repository.allCompletedProjects // אם "הושלם", הצג את שהושלמו
            else -> repository.getFilteredProjects(taskId) // אחרת, סנן לפי המשימה
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),emptyList())


    private val _uiProjects = MutableStateFlow<List<ProjectWithCurrentTask>>(emptyList())
    val uiProjects: StateFlow<List<ProjectWithCurrentTask>> = _uiProjects.asStateFlow()

    // 3. תצפית על שינויים מה-DB
    init {
        viewModelScope.launch {
            projects.collect { projectsFromDb ->
                // בכל פעם שה-DB מתעדכן, דרס את הרשימה המקומית
                _uiProjects.value = projectsFromDb
            }
        }
    }

    init {
        // טעינת רשימת המשימות הראשיות פעם אחת כשה-ViewModel נוצר
        viewModelScope.launch {
            repository.allMasterTasks.collect { tasks ->
                _masterTasks.value = tasks
            }
        }
    }

    suspend fun getAllProjectsForExport(): List<ProjectWithCurrentTask> {
        // אוספים את הרשימות מה-Flows .
        return repository.allActiveProjects.first()
    }



    // פונקציה שה-UI יקרא לה כשהמשתמש מחליף טאב
    fun setFilter(taskId: Long?) {
        _selectedFilterTaskId.value = taskId
    }

    suspend fun createNewProject(name: String): Long {
        val newProject = Project(name = name, generalNote = "")
        return repository.insertProject(newProject)
    }

    // הפונקציה הזו היא suspend כי היא קוראת לפונקציית suspend ב-Repository
    // היא מחזירה את ה-ID של הפרויקט החדש שנוצר
    suspend fun createNewProject(name: String, generalNote: String?): Long {
        val newProject = Project(name = name, generalNote = generalNote)
        return repository.insertProject(newProject)
    }

    fun onItemMove(fromPosition: Int, toPosition: Int) {
        val list = _uiProjects.value.toMutableList()

        Collections.swap(list, fromPosition, toPosition)

        _uiProjects.value = list
    }

    fun updateHistoeyOrder() {
        if (_selectedFilterTaskId.value != null){
            viewModelScope.launch {
                val updatedList = _uiProjects.value.map { repository.getHistory(it.historyId) }

                updatedList.forEachIndexed { index, card ->
                    card.displayOrder = index
                }

                repository.updateHistoryOrder(updatedList)
            }
        }
    }



}