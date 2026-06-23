// קובץ: NextTaskDialogFragment.kt
package com.example.flowtask.ui.details

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.flowtask.FlowTaskApplication
import com.example.flowtask.databinding.DialogNextTaskBinding
import com.example.flowtask.ui.ViewModelFactory
import com.example.flowtask.ui.main.ProjectDetailsActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder


class NextTaskDialogFragment : DialogFragment() {

    // משתנה שיחזיק את ה-Activity שהפעיל אותנו
    var listener: NextTaskDialogListener? = null

    // גישה ל-ViewModel של ה-Activity המארח
    private val viewModel: ProjectDetailsViewModel by activityViewModels {
        val projectId = requireActivity().intent.getLongExtra(ProjectDetailsActivity.EXTRA_PROJECT_ID, -1)
        ViewModelFactory(
            (requireActivity().application as FlowTaskApplication).repository,
            projectId
        )
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val binding = DialogNextTaskBinding.inflate(LayoutInflater.from(requireContext()))

        val adapter = SelectableTaskInDialogAdapter { masterTask ->
            listener?.onTaskSelectedInDialog(masterTask.taskId)
            dismiss()
        }
        binding.recyclerViewMasterTasks.adapter = adapter
        binding.recyclerViewMasterTasks.layoutManager = LinearLayoutManager(requireContext())

        viewModel.allMasterTasksForDialog.observe(this) { tasks ->
            adapter.submitList(tasks)
        }

        binding.buttonProjectCompleted.setOnClickListener {
            listener?.onProjectCompletedClicked()
            dismiss()
        }

        binding.buttonEditMasterList.setOnClickListener {
            listener?.onEditMasterListClicked()
            dismiss()
        }

        return MaterialAlertDialogBuilder(requireContext())
            .setView(binding.root)
            .create()
    }
}