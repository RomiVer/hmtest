package com.example.hmtestcode.presentation

sealed interface ProductListEvent {
    data object Retry : ProductListEvent
    data object LoadNextPage : ProductListEvent
}
