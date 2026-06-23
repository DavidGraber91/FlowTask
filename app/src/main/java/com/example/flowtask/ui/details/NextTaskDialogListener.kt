package com.example.flowtask.ui.details

interface NextTaskDialogListener {
    // מופעל כשהמשתמש בוחר משימה מהרשימה
    fun onTaskSelectedInDialog(taskId: Long)

    // מופעל כשהמשתמש לוחץ "הפרויקט הושלם"
    fun onProjectCompletedClicked()

    // מופעל כשהמשתמש לוחץ "ערוך רשימת משימות"
    fun onEditMasterListClicked()
}