package com.example.hmtestcode.domain.model

data class Pagination(
    val currentPage: Int,
    val nextPageNum: Int?,
    val totalPages: Int,
)

