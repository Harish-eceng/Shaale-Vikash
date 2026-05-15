package com.shaalevikas.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.databinding.ItemGalleryBinding
import com.shaalevikas.models.GalleryItem
import com.shaalevikas.utils.loadSchoolImage

class GalleryAdapter(private val onOpen: (GalleryItem) -> Unit) : ListAdapter<GalleryItem, GalleryAdapter.GalleryViewHolder>(Diff) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GalleryViewHolder {
        return GalleryViewHolder(ItemGalleryBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: GalleryViewHolder, position: Int) = holder.bind(getItem(position))

    inner class GalleryViewHolder(private val binding: ItemGalleryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: GalleryItem) = with(binding) {
            beforeImage.loadSchoolImage(item.beforeImage)
            afterImage.loadSchoolImage(item.afterImage)
            descriptionText.text = item.description
            root.setOnClickListener { onOpen(item) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<GalleryItem>() {
        override fun areItemsTheSame(oldItem: GalleryItem, newItem: GalleryItem) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: GalleryItem, newItem: GalleryItem) = oldItem == newItem
    }
}
