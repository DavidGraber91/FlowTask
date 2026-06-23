package com.example.flowtask.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.flowtask.data.database.dao.ProjectWithCurrentTask
import com.example.flowtask.databinding.ItemProjectCardBinding // Import ViewBinding
import java.util.Collections

class ProjectsAdapter(private val onProjectClicked: (ProjectWithCurrentTask) -> Unit) :
    ListAdapter<ProjectWithCurrentTask, ProjectsAdapter.ProjectViewHolder>(ProjectsComparator()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjectViewHolder {
        val binding = ItemProjectCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProjectViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProjectViewHolder, position: Int) {
        val current = getItem(position)
        holder.bind(current)
    }

    inner class ProjectViewHolder(private val binding: ItemProjectCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                onProjectClicked(getItem(adapterPosition))
            }
        }

        fun bind(project: ProjectWithCurrentTask) {
            binding.textViewProjectName.text = project.name
            binding.textViewCurrentTask.text = project.currentTaskName
        }
    }

    class ProjectsComparator : DiffUtil.ItemCallback<ProjectWithCurrentTask>() {
        override fun areItemsTheSame(oldItem: ProjectWithCurrentTask, newItem: ProjectWithCurrentTask): Boolean {
            return oldItem.projectId == newItem.projectId
        }

        override fun areContentsTheSame(oldItem: ProjectWithCurrentTask, newItem: ProjectWithCurrentTask): Boolean {
            return oldItem == newItem
        }
    }

    fun onItemMove(fromPosition: Int, toPosition: Int) {
        notifyItemMoved(fromPosition, toPosition)
    }
}