package com.example.flowtask.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.flowtask.data.FlowTaskRepository
import com.example.flowtask.ui.details.ProjectDetailsViewModel
import com.example.flowtask.ui.main.MainViewModel
import com.example.flowtask.ui.add.AddProjectViewModel
import com.example.flowtask.ui.managetasks.ManageTasksViewModel

class ViewModelFactory(
    private val repository: FlowTaskRepository,
    private val projectId: Long? = null // פרמטר אופציונלי עבור ProjectDetailsViewModel
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        if (modelClass.isAssignableFrom(ProjectDetailsViewModel::class.java)) {
            // אם לא סופק projectId, זרוק שגיאה
            val id = projectId ?: throw IllegalArgumentException("Project ID is missing for ProjectDetailsViewModel")
            @Suppress("UNCHECKED_CAST")
            return ProjectDetailsViewModel(repository, id) as T
        }

        if (modelClass.isAssignableFrom(AddProjectViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AddProjectViewModel(repository) as T
            }

        if (modelClass.isAssignableFrom(ManageTasksViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ManageTasksViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}