package com.pricehuntai.data.remote

data class ProductDto(
    val title: String = "",
    val price: String = "",
    val originalPrice: String = "",
    val discount: String = "",
    val platform: String = "",
    val image: String = "",
    val link: String = "",
    val rating: String = "",
    val delivery: String = "",
    val isBestDeal: Boolean = false
)
