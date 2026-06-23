package com.example.flowtask.ui.main

import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.flowtask.FlowTaskApplication
import com.example.flowtask.R
import com.example.flowtask.data.database.entities.MasterTask
import com.example.flowtask.databinding.ActivityMainBinding
import com.example.flowtask.ui.ViewModelFactory
import com.example.flowtask.ui.add.AddProjectActivity
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch
import java.io.OutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val mainViewModel: MainViewModel by viewModels {
        ViewModelFactory((application as FlowTaskApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar_main)
        setSupportActionBar(toolbar)

        val adapter = ProjectsAdapter { project ->
            // קח את הרשימה הנוכחית מה-ViewModel
            val currentProjectList = mainViewModel.projects.value
            val projectIds = currentProjectList.map { it.projectId }.toLongArray()
            val currentPosition = currentProjectList.indexOfFirst { it.projectId == project.projectId }

            val intent = Intent(this, ProjectDetailsActivity::class.java).apply {
                putExtra(ProjectDetailsActivity.EXTRA_PROJECT_ID, project.projectId)
                // *** העבר את הנתונים החדשים ***
                putExtra(ProjectDetailsActivity.EXTRA_PROJECT_IDS_ARRAY, projectIds)
                putExtra(ProjectDetailsActivity.EXTRA_CURRENT_POSITION, currentPosition)
                putExtra(ProjectDetailsActivity.EXTRA_CURRENT_TASK, project.currentTaskName)
            }
            startActivity(intent)
        }

        binding.recyclerViewProjects.adapter = adapter
        binding.recyclerViewProjects.layoutManager = LinearLayoutManager(this)

        // האזנה לרשימת הפרויקטים והגשתה ל-Adapter
        lifecycleScope.launch {
            mainViewModel.uiProjects.collect { projects ->
                adapter.submitList(projects)
            }
        }

        // האזנה לרשימת המשימות הראשית ובניית הטאבים
        lifecycleScope.launch {
            mainViewModel.masterTasks.collect { tasks ->
                setupTabs(tasks)
            }
        }

        binding.fabAddProject.setOnClickListener{
            val intent = Intent(this, AddProjectActivity::class.java)
            startActivity(intent)
        }



            val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP or ItemTouchHelper.DOWN, // מאפשר גרירה למעלה ולמטה
                0 // לא מאפשר החלקה (swipe)
            ) {
                override fun onMove(
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder,
                    target: RecyclerView.ViewHolder
                ): Boolean {
                    // קבלת מיקום התחלתי וסופי
                    val fromPosition = viewHolder.adapterPosition
                    val toPosition = target.adapterPosition

                    // הוזזת הרשימה ב-Adapter
                    //adapter.onItemMove(fromPosition, toPosition)


                    mainViewModel.onItemMove(fromPosition, toPosition)
                    return true // מאשר שהתנועה בוצעה
                }

                override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                    // לא רלוונטי לנו
                }

                // הפונקציה החשובה ביותר - נקראת כשהגרירה מסתיימת!
                override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                    super.clearView(recyclerView, viewHolder)

                    mainViewModel.updateHistoeyOrder()
                }
            }

        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(binding.recyclerViewProjects)
    }


    override fun onCreateOptionsMenu(menu: android.view.Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_export -> {
                lifecycleScope.launch {
                    exportProjectsToCsv()
                }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun onExportClicked() {
        val fileName = "flow_task_projects_${System.currentTimeMillis()}.csv" // שם קובץ ייחודי
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE) // קטגוריה זו מאפשרת פתיחת קבצים
            type = "text/csv" // סוג הקובץ
            putExtra(Intent.EXTRA_TITLE, fileName) // שם הקובץ שיוצע למשתמש
        }
    }

    private suspend fun exportProjectsToCsv() {
        val fileName = "flow_task_projects_${System.currentTimeMillis()}.csv"
        val subdirectory = "פרויקטור" // שם תיקיית המשנה בתוך ההורדות

        try {
            val projectsToExport = mainViewModel.getAllProjectsForExport()

            if (projectsToExport.isEmpty()) {
                Toast.makeText(this, "אין פרויקטים לייצוא", Toast.LENGTH_SHORT).show()
                return
            }

            val csvContent = StringBuilder()
            // כותרות העמודות ב-CSV (עם מרכאות ופיסוק נכון)
            csvContent.append("\"שם הפרויקט\",\"משימה נוכחית\"\n")

            // הוספת נתוני הפרויקטים
            projectsToExport.forEach { project ->
                // נמלט תווים מיוחדים (כגון מרכאות כפולות) עבור CSV
                val projectName = project.name.replace("\"", "\"\"")
                // אם אין משימה נוכחית, נציג "אין משימה"
                val currentTask = project.currentTaskName?.replace("\"", "\"\"") ?: "אין משימה"
                csvContent.append("\"$projectName\",\"$currentTask\"\n")
            }

            // יצירת URI באמצעות MediaStore.Downloads
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                // חשוב: ציון relativePath מאפשר לשמור בתיקיית משנה בתוך ההורדות
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/$subdirectory")
                }
                put(MediaStore.MediaColumns.IS_PENDING, 1) // מסמן שהקובץ עדיין נכתב
            }

            // הוספת קובץ חדש ל-MediaStore וקבלת URI
            val uri: Uri? = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)

            if (uri != null) {
                var outputStream: OutputStream? = null
                try {
                    outputStream = contentResolver.openOutputStream(uri)
                    outputStream?.write(csvContent.toString().toByteArray())

                    // עדכון IS_PENDING ל-0 לאחר סיום הכתיבה
                    contentValues.clear()
                    contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    contentResolver.update(uri, contentValues, null, null)

                    Toast.makeText(this, "הפרויקטים יוצאו בהצלחה לתיקיית הורדות/$subdirectory/$fileName", Toast.LENGTH_LONG).show()
                } finally {
                    outputStream?.close()
                }
            } else {
                Toast.makeText(this, "שגיאה: לא ניתן ליצור קובץ בתיקיית הורדות/$subdirectory", Toast.LENGTH_SHORT).show()
            }

        } catch (e: Exception) {
            Log.e("MainActivity", "שגיאה בייצוא הפרויקטים לקובץ CSV", e)
            Toast.makeText(this, "שגיאה בייצוא הפרויקטים: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }




    private fun setupTabs(tasks: List<MasterTask>) {
        binding.tabLayoutTasks.removeAllTabs()
        // הוספת טאב "הכל"
        binding.tabLayoutTasks.addTab(
            binding.tabLayoutTasks.newTab().setText("הכל").setTag(null)
        )
        // הוספת טאב עבור כל משימה
        tasks.forEach { task ->
            binding.tabLayoutTasks.addTab(
                binding.tabLayoutTasks.newTab().setText(task.taskName).setTag(task.taskId)
            )
        }

        // *** הוסף את הטאב "הושלם" בסוף ***
        binding.tabLayoutTasks.addTab(
            binding.tabLayoutTasks.newTab().setText("הושלם").setTag(MainViewModel.COMPLETED_FILTER_ID)
        )

        binding.tabLayoutTasks.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                val taskId = tab?.tag as? Long // יהיה null עבור טאב "הכל"
                mainViewModel.setFilter(taskId)
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }


}