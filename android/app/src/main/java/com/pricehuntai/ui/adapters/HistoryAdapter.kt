package com.pricehuntai.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pricehuntai.data.local.SearchHistoryEntity
import com.pricehuntai.databinding.ItemHistoryBinding
import java.text.DateFormat
import java.util.Date

class HistoryAdapter(private val onClick: (String) -> Unit) : ListAdapter<SearchHistoryEntity, HistoryAdapter.HistoryViewHolder>(Diff) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        return HistoryViewHolder(ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) = holder.bind(getItem(position))

    inner class HistoryViewHolder(private val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: SearchHistoryEntity) = with(binding) {
            queryText.text = item.query
            timeText.text = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(item.searchedAt))
            root.setOnClickListener { onClick(item.query) }
        }
    }

    object Diff : DiffUtil.ItemCallback<SearchHistoryEntity>() {
        override fun areItemsTheSame(oldItem: SearchHistoryEntity, newItem: SearchHistoryEntity) = oldItem.query == newItem.query
        override fun areContentsTheSame(oldItem: SearchHistoryEntity, newItem: SearchHistoryEntity) = oldItem == newItem
    }
}
