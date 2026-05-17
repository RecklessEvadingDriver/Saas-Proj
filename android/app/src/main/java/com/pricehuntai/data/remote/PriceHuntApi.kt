package com.pricehuntai.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface PriceHuntApi {
    @GET("search")
    suspend fun searchProducts(@Query("q") query: String): List<ProductDto>
}
