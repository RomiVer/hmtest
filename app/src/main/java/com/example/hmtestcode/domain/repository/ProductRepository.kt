package com.example.hmtestcode.domain.repository

import com.example.hmtestcode.domain.model.ProductListPage

interface ProductRepository {
    suspend fun getProducts(query: String = "jeans", page: Int = 1): Result<ProductListPage>
}
