package com.shaalevikas.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.databinding.ItemPledgeBinding
import com.shaalevikas.models.Pledge
import java.text.NumberFormat
import java.util.Locale

class PledgeAdapter : ListAdapter<Pledge, PledgeAdapter.PledgeViewHolder>(Diff) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PledgeViewHolder {
        return PledgeViewHolder(ItemPledgeBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: PledgeViewHolder, position: Int) = holder.bind(getItem(position))

    class PledgeViewHolder(private val binding: ItemPledgeBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Pledge) = with(binding) {
            nameText.text = item.name.ifBlank { "Anonymous supporter" }
            typeText.text = item.supportType
            amountText.text = if (item.amount > 0) {
                NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(item.amount)
            } else {
                "${item.quantity} units"
            }
        }
    }

    private object Diff : DiffUtil.ItemCallback<Pledge>() {
        override fun areItemsTheSame(oldItem: Pledge, newItem: Pledge) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Pledge, newItem: Pledge) = oldItem == newItem
    }
}
