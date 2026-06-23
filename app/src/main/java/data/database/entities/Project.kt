package com.example.flowtask.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// מייצג את טבלת הפרויקטים (Projects)
@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true)
    val projectId: Long = 0,
    var name: String,
    var generalNote: String?,
    var status: String = "active" // יכול להיות 'active' או 'completed'


)