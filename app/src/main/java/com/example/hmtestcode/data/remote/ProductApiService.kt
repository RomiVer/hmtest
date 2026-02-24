package com.example.hmtestcode.data.remote

import com.example.hmtestcode.data.remote.dto.SearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ProductApiService {

    @GET("search-services/v1/sv_se/search/resultpage")
    suspend fun searchProducts(
        @Query("touchPoint") touchPoint: String = "android",
        @Query("query") query: String,
        @Query("page") page: Int,
    ): SearchResponseDto
}

