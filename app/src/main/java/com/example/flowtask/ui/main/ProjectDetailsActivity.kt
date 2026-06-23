
package com.example.flowtask.ui.main

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.flowtask.FlowTaskApplication
import com.example.flowtask.R
import com.example.flowtask.data.database.dao.HistoryWithTaskName
import com.example.flowtask.databinding.ActivityProjectDetailsBinding
import com.example.flowtask.ui.ViewModelFactory
import com.example.flowtask.ui.details.NextTaskDialogFragment
import com.example.flowtask.ui.details.NextTaskDialogListener
import com.example.flowtask.ui.details.ProjectDetailsViewModel
import com.example.flowtask.ui.managetasks.ManageTasksActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.transition.MaterialSharedAxis
import com.example.flowtask.data.FlowTaskRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ProjectDetailsActivity : AppCompatActivity(), NextTaskDialogListener {

    companion object {
        const val EXTRA_PROJECT_ID = "extra_project_id"
        const val EXTRA_PROJECT_IDS_ARRAY = "extra_project_ids_array"
        const val EXTRA_CURRENT_POSITION = "extra_current_position"
        const val EXTRA_CURRENT_TASK = "extra_currrent_task"
    }

    var indexHistoryCurrent = -1


    private lateinit var binding: ActivityProjectDetailsBinding
    private val detailsViewModel: ProjectDetailsViewModel by viewModels {
        val projectId = intent.getLongExtra(EXTRA_PROJECT_ID, -1)
        if (projectId == -1L) {
            throw IllegalArgumentException("Project ID must be passed to ProjectDetailsActivity")
        }
        ViewModelFactory((application as FlowTaskApplication).repository, projectId)
    }

    private lateinit var gestureDetector: GestureDetector
    private var projectIds: LongArray? = null
    private var currentPosition: Int = -1
    private var taskName: String? = ""
    private var currentlyDisplayedTask: com.example.flowtask.data.database.dao.HistoryWithTaskName? = null

    private var swipeDirection: Int = MaterialSharedAxis.X

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProjectDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // קליטת הנתונים לניווט
        projectIds = intent.getLongArrayExtra(EXTRA_PROJECT_IDS_ARRAY)
        currentPosition = intent.getIntExtra(EXTRA_CURRENT_POSITION, -1)
        taskName = intent.getStringExtra(EXTRA_CURRENT_TASK)

        //val newTask= HistoryWithTaskName(0, 0,0,"", 0, taskName)
        //updateUiWithNewTask(newTask)




        setupToolbar()
        observeViewModel()
        setupListeners()
        setupNavigationButtons()
        setupSwipeGesture()
        setupOnBackPressed()
        //setupTextSwitcherAnimation()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbarDetails)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarDetails.setNavigationOnClickListener { finish() }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    detailsViewModel.project.collectLatest { project ->
                        project?.let {
                            binding.textViewProjectTitle.text = it.name
                            binding.textViewGeneralNote.text = it.generalNote ?: ""
                        }
                    }
                }



                // עדכן את ה-collectLatest הקיים של currentTaskDetails
                launch {
                    detailsViewModel.currentTaskDetails.collectLatest { taskDetails ->

                        taskDetails?.let {
                            // עדכון רק את ההערה, ללא אנימציה
                            updateSpecificNoteView(it.specificNote)

                        // כאן נטפל רק במקרים שהאינדקס הוא 0, כלומר המשימה הנוכחית
                            if (detailsViewModel.historyIndex.value != 0 || indexHistoryCurrent != 0){
                                updateUiWithNewTask(it)
                                indexHistoryCurrent = detailsViewModel.historyIndex.value
                            }
                        }
                    }
                }

//                launch {
//                    detailsViewModel.currentTaskDetails.collectLatest { taskDetails ->
//                        taskDetails?.let { updateUiWithNewTask(it) }
//                    }
//               }

                launch {
                    detailsViewModel.historyIndex.collectLatest { index ->
                        val isViewingHistory = index > 0
                        binding.textViewHistoryModeIndicator.visibility =
                            if (isViewingHistory) View.VISIBLE else View.GONE
                        // השבתת כפתור "בוצע" במצב היסטוריה
                        binding.buttonDone.isEnabled = !isViewingHistory
                        binding.editTextSpecificNote.isEnabled = !isViewingHistory
                    }
                }

            }
        }
    }


    private fun updateUiWithNewTask(newTask: com.example.flowtask.data.database.dao.HistoryWithTaskName) {
        // הגדר אנימציות רגילות במקום MaterialSharedAxis
        val slideInRight =
            android.view.animation.AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
        val slideOutLeft = android.view.animation.AnimationUtils.loadAnimation(
            this,
            android.R.anim.slide_out_right
        )

        val slideInLeft =
            android.view.animation.AnimationUtils.loadAnimation(this, R.anim.slide_in_right)
        val slideOutRight =
            android.view.animation.AnimationUtils.loadAnimation(this, R.anim.slide_out_left)


        if (swipeDirection != MaterialSharedAxis.X) {
            binding.textSwitcherCurrentTaskTitle.inAnimation = slideInRight
            binding.textSwitcherCurrentTaskTitle.outAnimation = slideOutLeft
        } else {
            binding.textSwitcherCurrentTaskTitle.inAnimation = slideInLeft
            binding.textSwitcherCurrentTaskTitle.outAnimation = slideOutRight
        }


        binding.textSwitcherCurrentTaskTitle.setText(newTask.taskName)


//        if (binding.editTextSpecificNote.text.toString() != (newTask.specificNote ?: "")) {
//            binding.editTextSpecificNote.setText(newTask.specificNote ?: "")
//        }
    }

    private fun updateSpecificNoteView(note: String?) {
        // עדכן את ההערה רק אם היא שונה
        val currentNote = binding.editTextSpecificNote.text.toString()
        val newNote = note ?: ""

        if (currentNote != newNote) {
            binding.editTextSpecificNote.setText(newNote)
        }
    }

    private fun setupTextSwitcher() {
        binding.textSwitcherCurrentTaskTitle.setFactory {
            val textView = TextView(this@ProjectDetailsActivity).apply {
                gravity = Gravity.CENTER
                setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_DisplayMedium)
                isSingleLine = false // חשוב לשמות ארוכים
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
            textView
        }
    }

    private fun setupListeners() {
        binding.editTextSpecificNote.doAfterTextChanged { text ->
            detailsViewModel.updateSpecificNote(text.toString())
        }
        binding.buttonEditProject.setOnClickListener {
            detailsViewModel.project.value?.let { showEditProjectDialog(it) }
        }
        binding.buttonDone.setOnClickListener {
            showNextTaskDialog()
        }
        binding.buttonDeleteProject.setOnClickListener {
            detailsViewModel.deleteProject()
            finish()
        }
    }

    private fun showNextTaskDialog() {
        val dialog = NextTaskDialogFragment()
        dialog.listener = this
        dialog.show(supportFragmentManager, "NextTaskDialog")
    }

    // --- מימוש פונקציות מה-Listener של הדיאלוג ---


    override fun onTaskSelectedInDialog(taskId: Long) {
        indexHistoryCurrent = -1
        detailsViewModel.completeCurrentTaskAndSetNext(taskId, null)
    }

    override fun onProjectCompletedClicked() {
        detailsViewModel.markProjectAsCompleted()
        finish()
    }

    override fun onEditMasterListClicked() {
        val intent = Intent(this, ManageTasksActivity::class.java)
        startActivity(intent)
    }


    private fun setupNavigationButtons() {
        val ids = projectIds
        if (ids == null || ids.size <= 1) {
            binding.buttonPrevProject.visibility = View.GONE
            binding.buttonNextProject.visibility = View.GONE
            return
        }

        binding.buttonPrevProject.visibility =
            if (currentPosition > 0) View.VISIBLE else View.INVISIBLE
        binding.buttonNextProject.visibility =
            if (currentPosition < ids.size - 1) View.VISIBLE else View.INVISIBLE

        binding.buttonPrevProject.setOnClickListener {
            navigateToProjectAt(currentPosition - 1)
        }

        binding.buttonNextProject.setOnClickListener {
            navigateToProjectAt(currentPosition + 1)
        }
    }

    private fun navigateToProjectAt(newPosition: Int) {
        projectIds?.let { ids ->
            val newProjectId = ids[newPosition]
            val isMovingForward = newPosition > currentPosition
            val intent = Intent(this, ProjectDetailsActivity::class.java).apply {
                putExtra(EXTRA_PROJECT_ID, newProjectId)
                putExtra(EXTRA_PROJECT_IDS_ARRAY, ids)
                putExtra(EXTRA_CURRENT_POSITION, newPosition)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivity(intent)
            if (isMovingForward) {
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            } else {
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
            }
        }
    }

    private fun showEditProjectDialog(project: com.example.flowtask.data.database.entities.Project) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_project, null)
        val nameInput =
            dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.edit_text_edit_project_name)
        val noteInput =
            dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.edit_text_edit_general_note)

        nameInput.setText(project.name)
        noteInput.setText(project.generalNote)

        MaterialAlertDialogBuilder(this)
            .setTitle("עריכת פרויקט")
            .setView(dialogView)
            .setNegativeButton("ביטול", null)
            .setPositiveButton("שמור") { _, _ ->
                val newName = nameInput.text.toString().trim()
                val newNote = noteInput.text.toString().trim()
                if (newName.isNotBlank()) {
                    detailsViewModel.updateProjectDetails(newName, newNote)
                } else {
                    Toast.makeText(this, "שם הפרויקט לא יכול להיות ריק", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }


    @SuppressLint("ClickableViewAccessibility")
    private fun setupSwipeGesture() {
        val gestureListener = object : GestureDetector.SimpleOnGestureListener() {
            private val swipeThreshold = 100
            private val swipeVelocityThreshold = 100

            override fun onFling(
                e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float
            ): Boolean {
                if (e1 == null) return false
                val diffX = e2.x - e1.x
                val diffY = e2.y - e1.y

                if (Math.abs(diffX) > Math.abs(diffY)) {
                    if (Math.abs(diffX) > swipeThreshold && Math.abs(velocityX) > swipeVelocityThreshold) {
                        if (diffX < 0) {
                            // החלקה שמאלה -> הצג משימה קודמת (אחורה בזמן)
                            swipeDirection = MaterialSharedAxis.X // הגדר כיוון
                            detailsViewModel.navigateHistoryBack()
                        } else {
                            //  החלקה ימינה -> הצג משימה חדשה יותר (קדימה בזמן)
                            swipeDirection = MaterialSharedAxis.Y // הגדר כיוון
                            detailsViewModel.navigateHistoryForward()
                        }
                        return true
                    }
                }
                return super.onFling(e1, e2, velocityX, velocityY)
            }
        }

        gestureDetector = GestureDetector(this, gestureListener)

        // *** חשוב: חבר את המאזין ל-TextSwitcher ולא ל-TextView שבתוכו ***
        binding.textSwitcherCurrentTaskTitle.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            true
        }
    }


    private fun setupTextSwitcherAnimation() {
        // TextSwitcher דורש מאיתנו להגדיר לו איך ליצור את ה-TextViews
        // שהוא ישתמש בהם.
        binding.textSwitcherCurrentTaskTitle.setFactory {
            // ניצור TextView חדש באופן פרוגרמטי עם העיצוב הרצוי
            val textView = TextView(this@ProjectDetailsActivity)
            textView.gravity = Gravity.CENTER
            // ודא שאתה משתמש בסגנון העיצוב הנכון מה-XML
            textView.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_HeadlineLarge)
            textView
        }
    }

    private fun setupOnBackPressed() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (detailsViewModel.historyIndex.value > 0) {
                    detailsViewModel.resetToCurrentTask()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }
}