package com.example.hmtestcode.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SearchResponseDto(
    @SerialName("searchHits") val searchHits: SearchHitsDto? = null,
    @SerialName("pagination") val pagination: PaginationDto? = null,
)

@Serializable
data class SearchHitsDto(
    @SerialName("productList") val productList: List<ProductDto> = emptyList(),
)

@Serializable
data class PaginationDto(
    @SerialName("currentPage") val currentPage: Int = 1,
    @SerialName("nextPageNum") val nextPageNum: Int? = null,
    @SerialName("totalPages") val totalPages: Int = 1,
)

@Serializable
data class ProductDto(
    @SerialName("id") val id: String? = null,
    @SerialName("productName") val productName: String? = null,
    @SerialName("prices") val prices: List<PriceDto> = emptyList(),
    @SerialName("productImage") val productImage: String? = null,
    @SerialName("swatches") val swatches: List<SwatchDto> = emptyList(),
)

@Serializable
data class PriceDto(
    @SerialName("formattedPrice") val formattedPrice: String? = null,
)

@Serializable
data class SwatchDto(
    @SerialName("colorName") val colorName: String? = null,
    @SerialName("colorCode") val colorCode: String? = null,
)
