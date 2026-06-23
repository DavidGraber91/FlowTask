package com.example.flowtask.ui.add

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.flowtask.FlowTaskApplication
import com.example.flowtask.data.database.entities.MasterTask
import com.example.flowtask.databinding.ActivityAddProjectBinding
import com.example.flowtask.ui.ViewModelFactory
import com.example.flowtask.ui.main.ProjectDetailsActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import android.view.View
import kotlinx.coroutines.flow.first

class AddProjectActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddProjectBinding

    private val addViewModel: AddProjectViewModel by viewModels {
        ViewModelFactory((application as FlowTaskApplication).repository)
    }

    // משתנים שיחזיקו את הבחירות של המשתמש
    private var selectedTaskId: Long? = null
    private var projectName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddProjectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        validateInputs() // בדיקה ראשונית
    }

    private fun setupListeners() {
        binding.toolbarAddProject.setNavigationOnClickListener { finish() }
        binding.buttonCancel.setOnClickListener { finish() }

        binding.editTextProjectName.doOnTextChanged { text, _, _, _ ->
            projectName = text.toString().trim()
            validateInputs()
        }

        binding.textSelectFirstTask.setOnClickListener {
            collectAndShowMasterTasksDialog()
        }

        binding.buttonConfirm.setOnClickListener {
            createProjectAndOpen()
        }
    }

    private fun validateInputs() {
        // נאפשר את כפתור האישור רק אם הוזן שם פרויקט ונבחרה משימה
        binding.buttonConfirm.isEnabled = projectName.isNotBlank() && selectedTaskId != null
    }

    private fun collectAndShowMasterTasksDialog() {
        // נתחיל לאסוף את הנתונים מה-ViewModel
        lifecycleScope.launch {
            addViewModel.masterTasks
                // first{} היא פונקציה נפלאה: היא לוקחת את הערך הראשון שמתאים לתנאי
                // ומבטלת את האיסוף אוטומטית.
                .first { tasks -> tasks.isNotEmpty() }
                .let { tasks ->
                    // עכשיו, כשאנחנו בטוחים שיש לנו רשימה לא ריקה, נציג את הדיאלוג
                    val taskNames = tasks.map { it.taskName }.toTypedArray()

                    MaterialAlertDialogBuilder(this@AddProjectActivity)
                        .setTitle("בחר משימה ראשונה")
                        .setItems(taskNames) { dialog, which ->
                            val selectedTask = tasks[which]
                            selectedTaskId = selectedTask.taskId
                            binding.textSelectFirstTask.text = selectedTask.taskName
                            binding.inputLayoutSpecificNote.visibility = View.VISIBLE
                            validateInputs()
                            dialog.dismiss()
                        }
                        .show()
                }
        }
    }

    private fun createProjectAndOpen() {
        lifecycleScope.launch {
            // ... כל הקוד של איסוף הנתונים ויצירת הפרויקט נשאר אותו הדבר ...
            val specificNote = binding.editTextSpecificNote.text.toString().trim()
            val generalNote = binding.editTextGeneralNote.text.toString().trim()
            val finalProjectName = projectName
            val finalTaskId = selectedTaskId!!

            addViewModel.createProject(
                projectName = finalProjectName,
                generalNote = generalNote,
                firstTaskId = finalTaskId,
                firstTaskNote = specificNote
            )

            Toast.makeText(this@AddProjectActivity, "פרויקט '$finalProjectName' נוצר!", Toast.LENGTH_SHORT).show()


            // *** במקום זה, פשוט סגור את המסך הנוכחי ***
            finish() // זה יחזיר את המשתמש למסך הראשי (MainActivity)
        }
    }


}