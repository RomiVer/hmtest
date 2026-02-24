package com.example.hmtestcode.domain.model

data class ColorSwatch(
    val name: String? = null,
    val hex: String? = null
)

data class Product(
    val id: String,
    val name: String,
    val formattedPrice: String? = null,
    val imageUrl: String? = null,
    val colorSwatches: List<ColorSwatch> = emptyList()
)
