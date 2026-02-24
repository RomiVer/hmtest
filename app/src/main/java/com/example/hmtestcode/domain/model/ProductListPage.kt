package com.example.hmtestcode.domain.model

data class ProductListPage(
    val products: List<Product> = emptyList(),
    val pagination: Pagination,
)


