package com.example.hmtestcode.presentation

import com.example.hmtestcode.domain.model.Pagination
import com.example.hmtestcode.domain.model.Product

/**
 * Immutable UI state for the product list screen.
 */
sealed interface ProductListUiState {

    /** Initial loading (first page). */
    data object Loading : ProductListUiState

    /** Products loaded successfully. */
    data class Success(
        val products: List<Product>,
        val pagination: Pagination,
        val currentPage: Int,
        val isLoadingNextPage: Boolean = false,
        val nextPageError: String? = null,
    ) : ProductListUiState

    /** The API returned zero products. */
    data class Empty(
        val message: String = "No products found.",
    ) : ProductListUiState

    /** An error occurred (first page load). Includes a user-friendly message. */
    data class Error(
        val message: String,
    ) : ProductListUiState
}
