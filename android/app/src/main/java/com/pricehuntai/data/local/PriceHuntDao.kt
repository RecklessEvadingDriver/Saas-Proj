package com.pricehuntai.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PriceHuntDao {
    @Query("SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT 30")
    fun observeHistory(): LiveData<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSearch(history: SearchHistoryEntity)

    @Query("DELETE FROM search_history")
    suspend fun clearHistory()

    @Query("SELECT * FROM wishlist ORDER BY savedAt DESC")
    fun observeWishlist(): LiveData<List<WishlistEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM wishlist WHERE link = :link)")
    suspend fun isWishlisted(link: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addWishlist(item: WishlistEntity)

    @Delete
    suspend fun removeWishlist(item: WishlistEntity)

    @Query("DELETE FROM wishlist WHERE link = :link")
    suspend fun removeWishlistByLink(link: String)
}
