package com.example.hmtestcode.presentation

import app.cash.turbine.test
import com.example.hmtestcode.domain.error.ProductError
import com.example.hmtestcode.domain.model.Pagination
import com.example.hmtestcode.domain.model.Product
import com.example.hmtestcode.domain.model.ProductListPage
import com.example.hmtestcode.domain.usecase.GetProductsUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getProducts: GetProductsUseCase = mockk()

    private lateinit var viewModel: ProductListViewModel

    private val sampleProduct = Product(id = "1", name = "Blue Jeans", formattedPrice = "$29.99")

    private fun pageSuccess(
        products: List<Product> = listOf(sampleProduct),
        currentPage: Int = 1,
        nextPageNum: Int? = null,
        totalPages: Int = 1,
    ) = Result.success(
        ProductListPage(
            products = products,
            pagination = Pagination(
                currentPage = currentPage,
                nextPageNum = nextPageNum,
                totalPages = totalPages,
            ),
        )
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel(): ProductListViewModel {
        return ProductListViewModel(getProducts)
    }

    @Test
    fun `initial state is Loading`() = runTest {
        coEvery { getProducts(page = any()) } returns pageSuccess()

        viewModel = buildViewModel()

        // Before coroutine runs, state should still be Loading
        assertInstanceOf(ProductListUiState.Loading::class.java, viewModel.uiState.value)
    }

    @Test
    fun `successful first page load transitions to Success`() = runTest {
        coEvery { getProducts(page = 1) } returns pageSuccess()

        viewModel = buildViewModel()

        viewModel.uiState.test {
            awaitItem() // Loading
            testDispatcher.scheduler.advanceUntilIdle()

            val success = awaitItem() as ProductListUiState.Success
            assertEquals(listOf(sampleProduct), success.products)
            assertEquals(1, success.currentPage)
            assertNull(success.nextPageError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `empty result transitions to Empty state`() = runTest {
        coEvery { getProducts(page = 1) } returns Result.failure(ProductError.EmptyResult())

        viewModel = buildViewModel()

        viewModel.uiState.test {
            awaitItem() // Loading
            testDispatcher.scheduler.advanceUntilIdle()

            val empty = awaitItem()
            assertInstanceOf(ProductListUiState.Empty::class.java, empty)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `network error on first page transitions to Error state`() = runTest {
        coEvery { getProducts(page = 1) } returns Result.failure(ProductError.NoInternet())

        viewModel = buildViewModel()

        viewModel.uiState.test {
            awaitItem() // Loading
            testDispatcher.scheduler.advanceUntilIdle()

            val error = awaitItem() as ProductListUiState.Error
            assertTrue(error.message.isNotBlank())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `retry resets to Loading then loads first page again`() = runTest {
        coEvery { getProducts(page = 1) } returns pageSuccess()

        viewModel = buildViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            awaitItem() // current Success state

            viewModel.onEvent(ProductListEvent.Retry)

            val loading = awaitItem()
            assertInstanceOf(ProductListUiState.Loading::class.java, loading)

            testDispatcher.scheduler.advanceUntilIdle()

            val success = awaitItem() as ProductListUiState.Success
            assertEquals(listOf(sampleProduct), success.products)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `LoadNextPage appends products to existing list`() = runTest {
        val page1Products = listOf(Product(id = "1", name = "Jeans A"))
        val page2Products = listOf(Product(id = "2", name = "Jeans B"))

        coEvery { getProducts(page = 1) } returns pageSuccess(
            products = page1Products,
            currentPage = 1,
            nextPageNum = 2,
            totalPages = 2,
        )
        coEvery { getProducts(page = 2) } returns pageSuccess(
            products = page2Products,
            currentPage = 2,
            nextPageNum = null,
            totalPages = 2,
        )

        viewModel = buildViewModel()
        testDispatcher.scheduler.advanceUntilIdle() // load page 1

        viewModel.uiState.test {
            awaitItem() // current Success with page 1

            viewModel.onEvent(ProductListEvent.LoadNextPage)

            val loadingMore = awaitItem() as ProductListUiState.Success
            assertTrue(loadingMore.isLoadingNextPage)

            testDispatcher.scheduler.advanceUntilIdle()

            val finalState = awaitItem() as ProductListUiState.Success
            assertEquals(page1Products + page2Products, finalState.products)
            assertEquals(2, finalState.currentPage)
            assertNull(finalState.pagination.nextPageNum)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `LoadNextPage failure shows nextPageError without losing existing products`() = runTest {
        val page1Products = listOf(Product(id = "1", name = "Jeans A"))

        coEvery { getProducts(page = 1) } returns pageSuccess(
            products = page1Products,
            currentPage = 1,
            nextPageNum = 2,
            totalPages = 2,
        )
        coEvery { getProducts(page = 2) } returns Result.failure(ProductError.Timeout())

        viewModel = buildViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            awaitItem() // current Success

            viewModel.onEvent(ProductListEvent.LoadNextPage)
            awaitItem() // isLoadingNextPage = true

            testDispatcher.scheduler.advanceUntilIdle()

            val errorState = awaitItem() as ProductListUiState.Success
            assertEquals(page1Products, errorState.products) // original products preserved
            assertTrue(errorState.nextPageError != null)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `LoadNextPage is ignored when no next page exists`() = runTest {
        coEvery { getProducts(page = 1) } returns pageSuccess(nextPageNum = null)

        viewModel = buildViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            awaitItem() as ProductListUiState.Success // current Success — no next page

            viewModel.onEvent(ProductListEvent.LoadNextPage)

            // No additional emission expected — state unchanged
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }
}


