package com.example.hmtestcode.data.repository

import com.example.hmtestcode.data.mapper.toDomain
import com.example.hmtestcode.data.remote.ProductApiService
import com.example.hmtestcode.domain.exception.NoInternetException
import com.example.hmtestcode.domain.model.ProductListPage
import com.example.hmtestcode.domain.repository.ProductRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val api: ProductApiService,
) : ProductRepository {

    override suspend fun getProducts(
        query: String,
        page: Int,
    ): Result<ProductListPage> = runCatching {
        api.searchProducts(query = query, page = page).toDomain()
    }.fold(
        onSuccess = { Result.success(it) },
        onFailure = { error ->
            val mapped = when (error) {
                is NoInternetException -> error
                is IOException -> NoInternetException(error.message ?: "Network error")
                else -> error
            }
            Result.failure(mapped)
        },
    )
}
