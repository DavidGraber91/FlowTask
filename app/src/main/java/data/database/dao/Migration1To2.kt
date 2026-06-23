
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // הוספת העמודה החדשה 'active' לטבלת 'master_tasks' עם ערך ברירת מחדל true
        database.execSQL("ALTER TABLE master_tasks ADD COLUMN active INTEGER NOT NULL DEFAULT 1")

    }
}