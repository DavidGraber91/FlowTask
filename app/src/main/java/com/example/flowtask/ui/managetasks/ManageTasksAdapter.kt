package com.example.flowtask.ui.managetasks

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.flowtask.data.database.entities.MasterTask
import com.example.flowtask.databinding.ItemManageTaskBinding

class ManageTasksAdapter(private val onDeleteClicked: (MasterTask) -> Unit) :
    ListAdapter<MasterTask, ManageTasksAdapter.TaskViewHolder>(TaskComparator()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemManageTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(private val binding: ItemManageTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.buttonDeleteTask.setOnClickListener {
                onDeleteClicked(getItem(adapterPosition))
            }
        }

        fun bind(masterTask: MasterTask) {
            binding.textViewTaskName.text = masterTask.taskName
        }
    }

    class TaskComparator : DiffUtil.ItemCallback<MasterTask>() {
        override fun areItemsTheSame(oldItem: MasterTask, newItem: MasterTask): Boolean {
            return oldItem.taskId == newItem.taskId
        }

        override fun areContentsTheSame(oldItem: MasterTask, newItem: MasterTask): Boolean {
            return oldItem == newItem
        }
    }
}