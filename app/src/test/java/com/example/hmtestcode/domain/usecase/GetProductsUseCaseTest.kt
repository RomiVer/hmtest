package com.example.hmtestcode.domain.usecase

import com.example.hmtestcode.domain.error.ProductError
import com.example.hmtestcode.domain.exception.NoInternetException
import com.example.hmtestcode.domain.model.Pagination
import com.example.hmtestcode.domain.model.Product
import com.example.hmtestcode.domain.model.ProductListPage
import com.example.hmtestcode.domain.repository.ProductRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.net.SocketTimeoutException

class GetProductsUseCaseTest {

    private val repository: ProductRepository = mockk()
    private val useCase = GetProductsUseCase(repository)

    private val samplePage = ProductListPage(
        products = listOf(Product(id = "1", name = "Blue Jeans")),
        pagination = Pagination(currentPage = 1, nextPageNum = null, totalPages = 1),
    )

    @Test
    fun `returns Success when repository returns non-empty products`() = runTest {
        coEvery { repository.getProducts(any(), any()) } returns Result.success(samplePage)

        val result = useCase(page = 1)

        assertTrue(result.isSuccess)
        assertEquals(samplePage, result.getOrNull())
    }

    @Test
    fun `returns EmptyResult failure when repository returns empty product list`() = runTest {
        val emptyPage = samplePage.copy(products = emptyList())
        coEvery { repository.getProducts(any(), any()) } returns Result.success(emptyPage)

        val result = useCase(page = 1)

        assertTrue(result.isFailure)
        assertInstanceOf(ProductError.EmptyResult::class.java, result.exceptionOrNull())
    }

    @Test
    fun `maps NoInternetException to ProductError NoInternet`() = runTest {
        coEvery {
            repository.getProducts(
                any(),
                any()
            )
        } returns Result.failure(NoInternetException())

        val result = useCase(page = 1)

        assertTrue(result.isFailure)
        assertInstanceOf(ProductError.NoInternet::class.java, result.exceptionOrNull())
    }

    @Test
    fun `maps SocketTimeoutException to ProductError Timeout`() = runTest {
        coEvery { repository.getProducts(any(), any()) } returns Result.failure(
            SocketTimeoutException()
        )

        val result = useCase(page = 1)

        assertTrue(result.isFailure)
        assertInstanceOf(ProductError.Timeout::class.java, result.exceptionOrNull())
    }

    @Test
    fun `maps retrofit HttpException to ProductError Server`() = runTest {
        val httpException = mockk<retrofit2.HttpException> {
            io.mockk.every { code() } returns 503
        }
        coEvery { repository.getProducts(any(), any()) } returns Result.failure(httpException)

        val result = useCase(page = 1)

        assertTrue(result.isFailure)
        assertInstanceOf(ProductError.Server::class.java, result.exceptionOrNull())
    }

    @Test
    fun `maps unknown exception to ProductError Unknown`() = runTest {
        coEvery {
            repository.getProducts(
                any(),
                any()
            )
        } returns Result.failure(RuntimeException("boom"))

        val result = useCase(page = 1)

        assertTrue(result.isFailure)
        assertInstanceOf(ProductError.Unknown::class.java, result.exceptionOrNull())
    }
}

