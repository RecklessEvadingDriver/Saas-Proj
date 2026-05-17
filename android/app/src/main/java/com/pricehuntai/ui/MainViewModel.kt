package com.pricehuntai.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.pricehuntai.data.local.SearchHistoryEntity
import com.pricehuntai.data.local.WishlistEntity
import com.pricehuntai.data.remote.ProductDto
import com.pricehuntai.data.repository.PriceHuntRepository
import com.pricehuntai.data.repository.UiState
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PriceHuntRepository(application)
    private val _searchState = MutableLiveData<UiState<List<ProductDto>>>(UiState.Idle)
    val searchState: LiveData<UiState<List<ProductDto>>> = _searchState
    val history: LiveData<List<SearchHistoryEntity>> = repository.history
    val wishlist: LiveData<List<WishlistEntity>> = repository.wishlist
    var lastQuery: String = ""
        private set

    fun search(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.length < 2) {
            _searchState.value = UiState.Error("Enter at least 2 characters to search.")
            return
        }
        lastQuery = cleanQuery
        _searchState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val results = repository.search(cleanQuery)
                _searchState.value = if (results.isEmpty()) UiState.Error("No live deals found. Try a more specific product name.") else UiState.Success(results)
            } catch (error: Exception) {
                _searchState.value = UiState.Error(error.localizedMessage ?: "Network or scraping error. Please retry.")
            }
        }
    }

    fun refresh() {
        if (lastQuery.isNotBlank()) search(lastQuery)
    }

    fun clearHistory() = viewModelScope.launch { repository.clearHistory() }

    fun toggleWishlist(product: ProductDto) = viewModelScope.launch { repository.toggleWishlist(product) }
}
