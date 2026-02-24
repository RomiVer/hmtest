package com.example.hmtestcode.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hmtestcode.domain.error.ProductError
import com.example.hmtestcode.domain.usecase.GetProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val getProducts: GetProductsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductListUiState>(ProductListUiState.Loading)
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

    private var currentPage = 1
    private var isLoadingPage = false

    init {
        loadFirstPage()
    }

    fun onEvent(event: ProductListEvent) {
        when (event) {
            ProductListEvent.Retry -> retry()
            ProductListEvent.LoadNextPage -> loadNextPage()
        }
    }

    private fun retry() {
        _uiState.value = ProductListUiState.Loading
        loadFirstPage()
    }

    private fun loadNextPage() {
        val current = _uiState.value
        if (current !is ProductListUiState.Success) return
        if (isLoadingPage) return
        if (current.pagination.nextPageNum == null) return

        val nextPage = current.pagination.nextPageNum
        isLoadingPage = true
        _uiState.update {
            (it as ProductListUiState.Success).copy(
                isLoadingNextPage = true,
                nextPageError = null
            )
        }

        viewModelScope.launch {
            getProducts(page = nextPage).fold(
                onSuccess = { response ->
                    currentPage = response.pagination.currentPage
                    Log.d(
                        "ProductListVM",
                        "Loaded page $currentPage, products: ${response.products.size}, nextPage: ${response.pagination.nextPageNum}"
                    )
                    _uiState.update { state ->
                        (state as ProductListUiState.Success).copy(
                            products = state.products + response.products,
                            pagination = response.pagination,
                            currentPage = currentPage,
                            isLoadingNextPage = false,
                            nextPageError = null,
                        )
                    }
                },
                onFailure = { error ->
                    Log.e("ProductListVM", "Failed to load page $nextPage: ${error.message}")
                    _uiState.update { state ->
                        (state as ProductListUiState.Success).copy(
                            isLoadingNextPage = false,
                            nextPageError = error.userMessage(),
                        )
                    }
                },
            )
            isLoadingPage = false
        }
    }

    private fun loadFirstPage() {
        viewModelScope.launch {
            getProducts(page = 1).fold(
                onSuccess = { response ->
                    currentPage = response.pagination.currentPage
                    _uiState.value = ProductListUiState.Success(
                        products = response.products,
                        pagination = response.pagination,
                        currentPage = currentPage,
                    )
                },
                onFailure = { error ->
                    _uiState.value = when (error) {
                        is ProductError.EmptyResult -> ProductListUiState.Empty(error.message)
                        else -> ProductListUiState.Error(error.userMessage())
                    }
                },
            )
        }
    }

    private fun Throwable.userMessage(): String = when (this) {
        is ProductError -> message
        else -> message ?: "Something went wrong."
    }
}








