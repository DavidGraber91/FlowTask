package com.example.flowtask.data

import com.example.flowtask.data.database.dao.FlowTaskDao
import com.example.flowtask.data.database.entities.*

// ה-Repository מקבל את ה-DAO כפרמטר תלות
class FlowTaskRepository(private val flowTaskDao: FlowTaskDao) {

    // --- קבלת זרמי נתונים (Flows) מה-DAO ---

    val allMasterTasks = flowTaskDao.getAllMasterTasks()
    val allActiveProjects = flowTaskDao.getActiveProjectsWithCurrentTask()

    fun getFilteredProjects(taskId: Long) = flowTaskDao.getActiveProjectsFilteredByTask(taskId)

    fun getProjectById(projectId: Long) = flowTaskDao.getProjectById(projectId)

    fun getProjectHistory(projectId: Long) = flowTaskDao.getProjectHistoryWithTaskNames(projectId)



    // --- פעולות כתיבה (Suspend functions) ---

    // מחזיר את ה-ID של הפרויקט החדש שנוצר
    suspend fun insertProject(project: Project): Long {
        return flowTaskDao.insertProject(project)
    }

    suspend fun isMasterTaskInUse(taskId: Long): Boolean {
        return flowTaskDao.isTaskInUse(taskId) == 1
    }


    suspend fun insertHistoryEntry(projectHistory: ProjectHistory) {
        var taskId = projectHistory.taskId
        projectHistory.displayOrder = getMaxDisplayOrder(taskId)
        flowTaskDao.insertHistoryEntry(projectHistory)
    }

    fun getHistory(historyId: Long) = flowTaskDao.getHistoryById(historyId)

    suspend fun updateProject(project: Project) {
        flowTaskDao.updateProject(project)
    }

    suspend fun deleteProject(project: Project) {
        flowTaskDao.deleteProject(project)
    }

    suspend fun insertMasterTask(taskName: String) {

        flowTaskDao.insertMasterTask(MasterTask(taskName = taskName, active = true, displayOrder = 0))
    }

    suspend fun deleteMasterTask(masterTask: MasterTask) {
        val currentTask = masterTask.copy(active = false)
        flowTaskDao.deleteMasterTask(currentTask)
    }

    suspend fun updateHistoryOrder(projects: List<ProjectHistory>) {
        flowTaskDao.updateHistores(projects) // נצטרך להוסיף את הפונקציה הזו ל-DAO
    }

    suspend fun getMaxDisplayOrder(taskId: Long): Int = flowTaskDao.getMaxDisplayOrder(taskId)

    val allCompletedProjects = flowTaskDao.getCompletedProjects()
}