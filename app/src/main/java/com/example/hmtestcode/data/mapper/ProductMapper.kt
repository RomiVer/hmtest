package com.example.hmtestcode.data.mapper

import com.example.hmtestcode.data.remote.dto.PaginationDto
import com.example.hmtestcode.data.remote.dto.ProductDto
import com.example.hmtestcode.data.remote.dto.SearchResponseDto
import com.example.hmtestcode.data.remote.dto.SwatchDto
import com.example.hmtestcode.domain.model.ColorSwatch
import com.example.hmtestcode.domain.model.Pagination
import com.example.hmtestcode.domain.model.Product
import com.example.hmtestcode.domain.model.ProductListPage

fun SearchResponseDto.toDomain(): ProductListPage = ProductListPage(
    products = searchHits?.productList?.mapNotNull { it.toDomainOrNull() } ?: emptyList(),
    pagination = pagination?.toDomain() ?: Pagination(
        currentPage = 1,
        nextPageNum = null,
        totalPages = 1,
    ),
)

private fun ProductDto.toDomainOrNull(): Product? {
    val productId = id ?: return null
    val productName = productName ?: return null
    return Product(
        id = productId,
        name = productName,
        formattedPrice = prices.firstOrNull()?.formattedPrice,
        imageUrl = productImage,
        colorSwatches = swatches.map { it.toDomain() },
    )
}

private fun SwatchDto.toDomain(): ColorSwatch = ColorSwatch(
    name = colorName,
    hex = colorCode,
)

private fun PaginationDto.toDomain(): Pagination = Pagination(
    currentPage = currentPage,
    nextPageNum = nextPageNum,
    totalPages = totalPages,
)
