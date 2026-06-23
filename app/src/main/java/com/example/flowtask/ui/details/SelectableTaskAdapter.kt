// קובץ חדש: SelectableTaskInDialogAdapter.kt
// מיקום: בתוך חבילת com.example.flowtask.ui.details

package com.example.flowtask.ui.details

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.flowtask.data.database.entities.MasterTask
import com.example.flowtask.databinding.ItemMasterTaskBinding // שימוש חוזר ב-layout שכבר קיים

class SelectableTaskInDialogAdapter(private val onTaskClicked: (MasterTask) -> Unit) :
    ListAdapter<MasterTask, SelectableTaskInDialogAdapter.TaskViewHolder>(SelectableTaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemMasterTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(private val binding: ItemMasterTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    onTaskClicked(getItem(adapterPosition))
                }
            }
        }

        fun bind(masterTask: MasterTask) {
            // ודא שה-ID בקובץ item_master_task.xml תואם
            binding.textViewTaskNameSelectable.text = masterTask.taskName
        }
    }

    class SelectableTaskDiffCallback : DiffUtil.ItemCallback<MasterTask>() {
        override fun areItemsTheSame(oldItem: MasterTask, newItem: MasterTask): Boolean {
            return oldItem.taskId == newItem.taskId
        }

        override fun areContentsTheSame(oldItem: MasterTask, newItem: MasterTask): Boolean {
            return oldItem == newItem
        }
    }
}