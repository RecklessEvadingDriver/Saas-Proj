package com.pricehuntai.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.pricehuntai.R
import com.pricehuntai.data.local.WishlistEntity
import com.pricehuntai.databinding.ItemWishlistBinding

class WishlistAdapter(private val onOpen: (String) -> Unit) : ListAdapter<WishlistEntity, WishlistAdapter.WishlistViewHolder>(Diff) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WishlistViewHolder {
        return WishlistViewHolder(ItemWishlistBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: WishlistViewHolder, position: Int) = holder.bind(getItem(position))

    inner class WishlistViewHolder(private val binding: ItemWishlistBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: WishlistEntity) = with(binding) {
            title.text = item.title
            price.text = item.price
            platform.text = item.platform
            Glide.with(image).load(item.image).placeholder(R.drawable.ic_product_placeholder).error(R.drawable.ic_product_placeholder).into(image)
            openButton.setOnClickListener { onOpen(item.link) }
        }
    }

    object Diff : DiffUtil.ItemCallback<WishlistEntity>() {
        override fun areItemsTheSame(oldItem: WishlistEntity, newItem: WishlistEntity) = oldItem.link == newItem.link
        override fun areContentsTheSame(oldItem: WishlistEntity, newItem: WishlistEntity) = oldItem == newItem
    }
}
