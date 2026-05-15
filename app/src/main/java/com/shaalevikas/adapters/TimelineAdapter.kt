package com.shaalevikas.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.databinding.ItemTimelineBinding
import com.shaalevikas.models.TimelineUpdate
import com.shaalevikas.utils.DateUtils

class TimelineAdapter : ListAdapter<TimelineUpdate, TimelineAdapter.TimelineViewHolder>(Diff) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TimelineViewHolder {
        return TimelineViewHolder(ItemTimelineBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: TimelineViewHolder, position: Int) = holder.bind(getItem(position))

    class TimelineViewHolder(private val binding: ItemTimelineBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: TimelineUpdate) = with(binding) {
            titleText.text = item.title
            messageText.text = item.message
            dateText.text = DateUtils.format(item.timestamp)
        }
    }

    private object Diff : DiffUtil.ItemCallback<TimelineUpdate>() {
        override fun areItemsTheSame(oldItem: TimelineUpdate, newItem: TimelineUpdate) = oldItem.title == newItem.title && oldItem.timestamp == newItem.timestamp
        override fun areContentsTheSame(oldItem: TimelineUpdate, newItem: TimelineUpdate) = oldItem == newItem
    }
}
