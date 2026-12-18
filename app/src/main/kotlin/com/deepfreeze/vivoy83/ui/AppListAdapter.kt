package com.deepfreeze.vivoy83.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.deepfreeze.vivoy83.databinding.ItemAppRowBinding
import com.deepfreeze.vivoy83.model.AppEntry

class AppListAdapter(
    private val selectedPackages: Set<String>,
    private val onToggleSelection: (AppEntry, Boolean) -> Unit
) : ListAdapter<AppEntry, AppListAdapter.ViewHolder>(DIFF) {

    class ViewHolder(val binding: ItemAppRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAppRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val app = getItem(position)
        with(holder.binding) {
            appName.text = app.label
            packageName.text = app.packageName
            statusText.text = app.status.label
            sizeText.text = app.sizeBytes?.let { "${it / (1024 * 1024)} MB" } ?: "Size unknown"
            selectBox.setOnCheckedChangeListener(null)
            selectBox.isEnabled = app.isEligibleForRestriction
            selectBox.isChecked = selectedPackages.contains(app.packageName)
            selectBox.setOnCheckedChangeListener { _, isChecked ->
                onToggleSelection(app, isChecked)
            }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<AppEntry>() {
            override fun areItemsTheSame(oldItem: AppEntry, newItem: AppEntry) =
                oldItem.packageName == newItem.packageName

            override fun areContentsTheSame(oldItem: AppEntry, newItem: AppEntry) =
                oldItem == newItem
        }
    }
}
