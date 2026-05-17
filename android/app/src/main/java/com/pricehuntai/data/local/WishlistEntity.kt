package com.pricehuntai.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wishlist")
data class WishlistEntity(
    @PrimaryKey val link: String,
    val title: String,
    val price: String,
    val originalPrice: String,
    val discount: String,
    val platform: String,
    val image: String,
    val rating: String,
    val delivery: String,
    val savedAt: Long = System.currentTimeMillis()
)
