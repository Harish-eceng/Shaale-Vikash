package com.shaalevikas.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.databinding.ItemNeedCardBinding
import com.shaalevikas.models.Need
import com.shaalevikas.utils.DateUtils
import com.shaalevikas.utils.loadSchoolImage
import java.text.NumberFormat
import java.util.Locale

class NeedAdapter(
    private val adminMode: Boolean = false,
    private val onOpen: (Need) -> Unit,
    private val onPledge: (Need) -> Unit,
    private val onEdit: (Need) -> Unit = {},
    private val onDelete: (Need) -> Unit = {},
    private val onComplete: (Need) -> Unit = {}
) : ListAdapter<Need, NeedAdapter.NeedViewHolder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NeedViewHolder {
        val binding = ItemNeedCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NeedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NeedViewHolder, position: Int) = holder.bind(getItem(position))

    inner class NeedViewHolder(private val binding: ItemNeedCardBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(need: Need) = with(binding) {
            val displayImage = when {
                need.status == Need.STATUS_COMPLETED && need.afterImageUrl.isNotBlank() -> need.afterImageUrl
                need.imageUrl.isNotBlank() -> need.imageUrl
                else -> need.beforeImageUrl
            }
            needImage.loadSchoolImage(displayImage)
            titleText.text = need.title
            descriptionText.text = need.description
            categoryText.text = need.category
            costText.text = NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(need.estimatedCost)
            progressText.text = "${need.pledgedPercentage}% pledged"
            progressBar.progress = need.pledgedPercentage
            deadlineText.text = "${DateUtils.urgencyLabel(need.deadline)} • ${DateUtils.format(need.deadline)}"
            statusText.text = need.status

            pledgeButton.visibility = if (adminMode) View.GONE else View.VISIBLE
            adminActions.visibility = if (adminMode) View.VISIBLE else View.GONE

            root.setOnClickListener { onOpen(need) }
            pledgeButton.setOnClickListener { onPledge(need) }
            editButton.setOnClickListener { onEdit(need) }
            deleteButton.setOnClickListener { onDelete(need) }
            completeButton.setOnClickListener { onComplete(need) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<Need>() {
        override fun areItemsTheSame(oldItem: Need, newItem: Need) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Need, newItem: Need) = oldItem == newItem
    }
}
