package com.hiretrack.app.ui.applications

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.databinding.ItemApplicationBinding
import com.hiretrack.app.ui.labelRes

class ApplicationAdapter(
    private val onClick: (JobApplication) -> Unit
) : ListAdapter<JobApplication, ApplicationAdapter.Holder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
        ItemApplicationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(getItem(position))

    inner class Holder(private val binding: ItemApplicationBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: JobApplication) {
            binding.role.text = item.role
            binding.company.text = item.company
            binding.status.setText(item.status.labelRes)
            binding.root.setOnClickListener { onClick(item) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<JobApplication>() {
        override fun areItemsTheSame(oldItem: JobApplication, newItem: JobApplication) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: JobApplication, newItem: JobApplication) =
            oldItem == newItem
    }
}
