package com.hiretrack.app.ui.jobs

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hiretrack.app.databinding.ItemJobBinding
import com.hiretrack.app.domain.RemoteJob

class JobAdapter(
    private val onOpen: (RemoteJob) -> Unit,
    private val onSave: (RemoteJob) -> Unit
) : ListAdapter<RemoteJob, JobAdapter.Holder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
        ItemJobBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(getItem(position))

    inner class Holder(private val binding: ItemJobBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(job: RemoteJob) {
            binding.title.text = job.title
            binding.company.text = listOf(job.company, job.location)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
            binding.tags.text = job.tags.take(3).joinToString(" · ")
            binding.root.setOnClickListener { onOpen(job) }
            binding.saveButton.setOnClickListener { onSave(job) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<RemoteJob>() {
        override fun areItemsTheSame(oldItem: RemoteJob, newItem: RemoteJob) = oldItem.slug == newItem.slug
        override fun areContentsTheSame(oldItem: RemoteJob, newItem: RemoteJob) = oldItem == newItem
    }
}
