package com.example.flowtask

import android.app.Application
import com.example.flowtask.data.FlowTaskRepository
import com.example.flowtask.data.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class FlowTaskApplication : Application() {
    // הגדרת CoroutineScope שיחיה כל עוד האפליקציה חיה
    private val applicationScope = CoroutineScope(SupervisorJob())

    // שימוש ב-lazy כדי שהאובייקטים ייווצרו רק כשניגשים אליהם בפעם הראשונה
    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    val repository by lazy { FlowTaskRepository(database.flowTaskDao()) }
}