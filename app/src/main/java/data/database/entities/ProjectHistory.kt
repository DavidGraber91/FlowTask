package com.example.flowtask.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

// מייצג את טבלת ההיסטוריה - לב האפליקציה
@Entity(
    tableName = "project_history",
    foreignKeys = [
        ForeignKey(
            entity = Project::class,
            parentColumns = ["projectId"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE // אם פרויקט נמחק, כל ההיסטוריה שלו נמחקת
        ),
        ForeignKey(
            entity = MasterTask::class,
            parentColumns = ["taskId"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.RESTRICT // לא מאפשר למחוק משימה ראשית אם היא בשימוש
        )
    ]
)
data class ProjectHistory(
    @PrimaryKey(autoGenerate = true)
    val historyId: Long = 0,
    val projectId: Long, // מפתח זר לטבלת Projects
    val taskId: Long,    // מפתח זר לטבלת MasterTasks
    val specificNote: String?,
    val timestamp: Long = System.currentTimeMillis(), // חותמת זמן כדי לדעת את הסדר

    @ColumnInfo(name = "display_order")
    var displayOrder: Int = 0
)