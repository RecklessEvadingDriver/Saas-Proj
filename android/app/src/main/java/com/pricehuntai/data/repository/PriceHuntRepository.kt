package com.pricehuntai.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.pricehuntai.data.local.PriceHuntDatabase
import com.pricehuntai.data.local.SearchHistoryEntity
import com.pricehuntai.data.local.WishlistEntity
import com.pricehuntai.data.remote.ProductDto
import com.pricehuntai.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PriceHuntRepository(context: Context) {
    private val dao = PriceHuntDatabase.getInstance(context).dao()
    private val api = RetrofitClient.api

    val history: LiveData<List<SearchHistoryEntity>> = dao.observeHistory()
    val wishlist: LiveData<List<WishlistEntity>> = dao.observeWishlist()

    suspend fun search(query: String): List<ProductDto> = withContext(Dispatchers.IO) {
        dao.saveSearch(SearchHistoryEntity(query.trim()))
        api.searchProducts(query.trim())
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) { dao.clearHistory() }

    suspend fun toggleWishlist(product: ProductDto): Boolean = withContext(Dispatchers.IO) {
        val exists = dao.isWishlisted(product.link)
        if (exists) {
            dao.removeWishlistByLink(product.link)
            false
        } else {
            dao.addWishlist(product.toWishlistEntity())
            true
        }
    }

    private fun ProductDto.toWishlistEntity() = WishlistEntity(
        link = link,
        title = title,
        price = price,
        originalPrice = originalPrice,
        discount = discount,
        platform = platform,
        image = image,
        rating = rating,
        delivery = delivery
    )
}
