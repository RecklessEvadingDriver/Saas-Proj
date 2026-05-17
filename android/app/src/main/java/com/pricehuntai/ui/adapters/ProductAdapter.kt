package com.pricehuntai.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.pricehuntai.R
import com.pricehuntai.data.remote.ProductDto
import com.pricehuntai.databinding.ItemProductBinding

class ProductAdapter(
    private val onBuy: (ProductDto) -> Unit,
    private val onWish: (ProductDto) -> Unit,
    private val onShare: (ProductDto) -> Unit,
    private val onCopy: (ProductDto) -> Unit
) : ListAdapter<ProductDto, ProductAdapter.ProductViewHolder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) = holder.bind(getItem(position))

    inner class ProductViewHolder(private val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ProductDto) = with(binding) {
            title.text = item.title
            price.text = item.price
            originalPrice.text = item.originalPrice.ifBlank { "MRP unavailable" }
            discount.text = item.discount.ifBlank { "Live price" }
            platform.text = item.platform
            rating.text = item.rating.ifBlank { "Rating unavailable" }
            delivery.text = item.delivery.ifBlank { "Check delivery on store" }
            bestDealBadge.text = if (item.isBestDeal) "Best Deal • Lowest Price" else "Live Deal"
            Glide.with(productImage).load(item.image).placeholder(R.drawable.ic_product_placeholder).error(R.drawable.ic_product_placeholder).into(productImage)
            buyButton.setOnClickListener { onBuy(item) }
            wishlistButton.setOnClickListener { onWish(item) }
            shareButton.setOnClickListener { onShare(item) }
            copyButton.setOnClickListener { onCopy(item) }
        }
    }

    object Diff : DiffUtil.ItemCallback<ProductDto>() {
        override fun areItemsTheSame(oldItem: ProductDto, newItem: ProductDto) = oldItem.link == newItem.link
        override fun areContentsTheSame(oldItem: ProductDto, newItem: ProductDto) = oldItem == newItem
    }
}
