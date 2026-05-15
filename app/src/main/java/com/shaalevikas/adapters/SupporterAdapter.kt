package com.shaalevikas.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.databinding.ItemSupporterBinding
import com.shaalevikas.models.Supporter
import com.shaalevikas.utils.loadSchoolImage
import java.text.NumberFormat
import java.util.Locale

class SupporterAdapter : ListAdapter<Supporter, SupporterAdapter.SupporterViewHolder>(Diff) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SupporterViewHolder {
        return SupporterViewHolder(ItemSupporterBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: SupporterViewHolder, position: Int) = holder.bind(getItem(position), position + 1)

    class SupporterViewHolder(private val binding: ItemSupporterBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Supporter, rank: Int) = with(binding) {
            rankText.text = "#$rank"
            avatarImage.loadSchoolImage(item.profileImage)
            nameText.text = item.name
            badgeText.text = item.badge
            detailText.text = item.contributionDetails
            amountText.text = NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(item.totalContribution)
        }
    }

    private object Diff : DiffUtil.ItemCallback<Supporter>() {
        override fun areItemsTheSame(oldItem: Supporter, newItem: Supporter) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Supporter, newItem: Supporter) = oldItem == newItem
    }
}
