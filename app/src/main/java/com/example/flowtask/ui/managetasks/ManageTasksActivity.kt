package com.example.flowtask.ui.managetasks

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.flowtask.FlowTaskApplication
import com.example.flowtask.R
import com.example.flowtask.databinding.ActivityManageTasksBinding
import com.example.flowtask.ui.ViewModelFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ManageTasksActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManageTasksBinding
    private val viewModel: ManageTasksViewModel by viewModels {
        ViewModelFactory((application as FlowTaskApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageTasksBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbarManageTasks.setNavigationOnClickListener { finish() }

        val adapter = ManageTasksAdapter { task ->
            // מה קורה כשלוחצים על כפתור המחיקה
            viewModel.deleteMasterTask(task).observe(this) { success ->
                if (!success) {
                    Toast.makeText(this, "לא ניתן למחוק משימה שנמצאת בשימוש בפרויקט פעיל", Toast.LENGTH_LONG).show()
                }
                // אם המחיקה הצליחה, הרשימה תתעדכן אוטומטית בזכות ה-LiveData.
            }
        }

        binding.recyclerViewManageTasks.adapter = adapter
        binding.recyclerViewManageTasks.layoutManager = LinearLayoutManager(this)

        // האזנה לרשימת המשימות מה-ViewModel
        viewModel.masterTasks.observe(this) { tasks ->
            adapter.submitList(tasks)
        }

        // מאזין לכפתור הצף (+)
        binding.fabAddMasterTask.setOnClickListener {
            showAddTaskDialog()
        }
    }

    private fun showAddTaskDialog() {
        val input = EditText(this)
        input.setHint("שם המשימה החדשה")

        MaterialAlertDialogBuilder(this)
            .setTitle("הוספת משימה חדשה")
            .setView(input)
            .setNegativeButton("ביטול", null)
            .setPositiveButton("הוסף") { _, _ ->
                val taskName = input.text.toString().trim()
                if (taskName.isNotBlank()) {
                    viewModel.insertMasterTask(taskName)
                }
            }
            .show()
    }
}