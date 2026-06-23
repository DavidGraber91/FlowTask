package com.example.flowtask.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.flowtask.data.database.dao.FlowTaskDao
import com.example.flowtask.data.database.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.room.migration.Migration

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // הוספת העמודה החדשה 'active' לטבלת 'master_tasks' עם ערך ברירת מחדל true
        database.execSQL("ALTER TABLE master_tasks ADD COLUMN active INTEGER NOT NULL DEFAULT 1")

    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE project_history ADD COLUMN display_order INTEGER NOT NULL DEFAULT 0")

        database.execSQL("ALTER TABLE master_tasks ADD COLUMN display_order INTEGER NOT NULL DEFAULT 0")

    }
}

@Database(entities = [Project::class, MasterTask::class, ProjectHistory::class], version = 3)
abstract class AppDatabase : RoomDatabase() {

    abstract fun flowTaskDao(): FlowTaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flowtask_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addMigrations(MIGRATION_2_3)
                    .addCallback(AppDatabaseCallback(scope))
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    // Callback לאתחול בסיס הנתונים עם נתונים התחלתיים
    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.flowTaskDao())
                }
            }
        }

        suspend fun populateDatabase(dao: FlowTaskDao) {
            // נוסיף את המשימות הראשוניות שהגדרת באפיון
            dao.insertMasterTask(MasterTask(taskName = "לדבר עם הבוס", active = true, displayOrder = 0))
            dao.insertMasterTask(MasterTask(taskName = "להתייעץ עם הצוות", active = true, displayOrder = 1))
            dao.insertMasterTask(MasterTask(taskName = "בהמתנה", active = true, displayOrder = 2))
            dao.insertMasterTask(MasterTask(taskName = "לשלוח לגרפיקאית", active = true, displayOrder = 3))
        }
    }
}