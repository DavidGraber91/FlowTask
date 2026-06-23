package com.example.flowtask.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// מייצג את טבלת המשימות הראשית (MasterTasks)
@Entity(tableName = "master_tasks")
data class MasterTask(
    @PrimaryKey(autoGenerate = true)
    val taskId: Long = 0,
    val taskName: String,
    val active: Boolean,
    @ColumnInfo(name = "display_order")
    var displayOrder: Int
)