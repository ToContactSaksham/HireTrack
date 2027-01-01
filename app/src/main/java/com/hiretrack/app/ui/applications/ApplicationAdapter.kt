package com.hiretrack.app.ui.applications

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hiretrack.app.R
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.databinding.ItemApplicationBinding
import com.hiretrack.app.ui.colorRes
import com.hiretrack.app.ui.formatDateTime
import com.hiretrack.app.ui.labelRes

class ApplicationAdapter(
    private val onClick: (JobApplication) -> Unit,
    private val onFavorite: (JobApplication) -> Unit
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
            val color = ContextCompat.getColor(binding.root.context, item.status.colorRes)
            binding.status.setTextColor(color)
            binding.avatar.text = item.company.take(1).uppercase()
            binding.avatar.backgroundTintList = ColorStateList.valueOf(color)
            binding.interview.isVisible = item.interviewAt != null
            binding.interview.text = item.interviewAt?.let(::formatDateTime).orEmpty()
            binding.favorite.setImageResource(if (item.favorite) R.drawable.ic_star else R.drawable.ic_star_outline)
            binding.favorite.setOnClickListener { onFavorite(item) }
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
