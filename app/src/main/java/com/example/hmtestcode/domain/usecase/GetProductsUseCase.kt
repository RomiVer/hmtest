package com.example.hmtestcode.domain.usecase

import com.example.hmtestcode.domain.error.ProductError
import com.example.hmtestcode.domain.exception.NoInternetException
import com.example.hmtestcode.domain.model.ProductListPage
import com.example.hmtestcode.domain.repository.ProductRepository
import java.net.SocketTimeoutException
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val repository: ProductRepository,
) {

    suspend operator fun invoke(
        query: String = "jeans",
        page: Int = 1,
    ): Result<ProductListPage> {
        return repository.getProducts(query, page).fold(
            onSuccess = { response ->
                if (response.products.isEmpty()) {
                    Result.failure(ProductError.EmptyResult())
                } else {
                    Result.success(response)
                }
            },
            onFailure = { throwable ->
                Result.failure(throwable.toProductError())
            },
        )
    }

    private fun Throwable.toProductError(): ProductError = when (this) {
        is ProductError -> this
        is NoInternetException -> ProductError.NoInternet()
        is SocketTimeoutException -> ProductError.Timeout()
        is retrofit2.HttpException -> ProductError.Server(code())
        else -> ProductError.Unknown(message ?: "Unknown error")
    }
}



