package com.example.flowtask.data.database.dao

import androidx.room.*
import com.example.flowtask.data.database.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FlowTaskDao {

    // --- פעולות הוספה ועדכון ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: Project): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMasterTask(masterTask: MasterTask)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryEntry(projectHistory: ProjectHistory)

    @Update
    suspend fun updateProject(project: Project)

    // --- פעולות מחיקה ---

    @Delete
    suspend fun deleteProject(project: Project)

    @Update
    suspend fun deleteMasterTask(masterTask: MasterTask)

    @Update
    suspend fun updateHistores(projects: List<ProjectHistory>)


    // --- שאילתות שליפה (Queries) ---

    //קבלת האינדקס הגבוה של משימה ספציפית
    @Query( """
        SELECT COALESCE(MAX(display_order), -1) 
        FROM project_history ph
        WHERE ph.taskId = :taskId
        """ )
    suspend fun getMaxDisplayOrder(taskId: Long): Int

    // שליפת כל המשימות הראשיות (עבור הדיאלוג)
    @Query("SELECT * FROM master_tasks WHERE active = true ORDER BY taskName ASC")
    fun getAllMasterTasks(): Flow<List<MasterTask>>

    //החזרת היסטוריה לפי הID
    @Query("SELECT * FROM PROJECT_HISTORY ph WHERE :historyId = ph.historyId")
    fun getHistoryById(historyId: Long): ProjectHistory
    // שליפת כל הפרויקטים הפעילים עם המשימה הנוכחית שלהם
    // זוהי שאילתה מורכבת שמאחדת בין 3 הטבלאות
    @Query("""
        SELECT p.projectId, p.name, ph.historyId, mt.taskName AS currentTaskName,
            ph.taskId AS currentTaskId , ph.display_order AS displayOrder
        FROM projects p
        INNER JOIN (
            SELECT projectId, MAX(timestamp) AS max_timestamp
            FROM project_history
            GROUP BY projectId
        ) AS latest_history ON p.projectId = latest_history.projectId
        INNER JOIN project_history ph ON latest_history.projectId = ph.projectId AND latest_history.max_timestamp = ph.timestamp
        INNER JOIN master_tasks mt ON ph.taskId = mt.taskId
        WHERE p.status = 'active'
        ORDER BY ph.display_order ASC
    """)
    fun getActiveProjectsWithCurrentTask(): Flow<List<ProjectWithCurrentTask>>
//

    // אותה שאילתה, אבל מסוננת לפי משימה ספציפית
    @Query("""
        SELECT p.projectId, p.name, ph.historyId, mt.taskName AS currentTaskName,
            ph.taskId AS currentTaskId, ph.display_order AS displayOrder
        FROM projects p
        INNER JOIN (
            SELECT projectId, MAX(timestamp) AS max_timestamp
            FROM project_history
            GROUP BY projectId
        ) AS latest_history ON p.projectId = latest_history.projectId
        INNER JOIN project_history ph ON latest_history.projectId = ph.projectId AND latest_history.max_timestamp = ph.timestamp
        INNER JOIN master_tasks mt ON ph.taskId = mt.taskId
        WHERE p.status = 'active' AND mt.taskId = :taskId
        ORDER BY ph.display_order ASC
    """)
    fun getActiveProjectsFilteredByTask(taskId: Long): Flow<List<ProjectWithCurrentTask>>

    // שליפת פרויקט ספציפי
    @Query("SELECT * FROM projects WHERE projectId = :projectId")
    fun getProjectById(projectId: Long): Flow<Project>


    // שליפת כל ההיסטוריה של פרויקט מסוים, עם שמות המשימות
    @Query("""
        SELECT ph.*, mt.taskName 
        FROM project_history ph
        JOIN master_tasks mt ON ph.taskId = mt.taskId
        WHERE ph.projectId = :projectId
        ORDER BY ph.timestamp DESC
    """)
    fun getProjectHistoryWithTaskNames(projectId: Long): Flow<List<HistoryWithTaskName>>

    @Query("""
        SELECT p.projectId, p.name,  0 AS historyId, 'הושלם' AS currentTaskName, 0 AS currentTaskId, 0 AS displayOrder
        FROM projects p
        WHERE p.status = 'completed'
        ORDER BY p.name ASC
    """)
    fun getCompletedProjects(): Flow<List<ProjectWithCurrentTask>>

    // הפונקציה מחזירה 1 אם המשימה בשימוש, ו-0 אם לא.
    @Query("""
    SELECT EXISTS(
        SELECT 1 FROM Project_history
        WHERE taskId = :taskId AND historyId IN (
            SELECT MAX(historyId) FROM Project_history WHERE projectId IN (SELECT projectId FROM Projects WHERE status = 'active') GROUP BY projectId
        )
    )
""")
    suspend fun isTaskInUse(taskId: Long): Int
}


// Data classes כדי להחזיק את התוצאות המורכבות של השאילתות
data class ProjectWithCurrentTask(
    val projectId: Long,
    val name: String,
    val historyId: Long,
    val currentTaskName: String,
    val currentTaskId: Long,
    var displayOrder: Int
)

data class HistoryWithTaskName(
    val historyId: Long,
    val projectId: Long,
    val taskId: Long,
    val specificNote: String?,
    val timestamp: Long,
    val taskName: String? // השדה שהצטרף מה-JOIN
)