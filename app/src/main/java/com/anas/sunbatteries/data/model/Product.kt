package com.anas.sunbatteries.data.model

data class Product(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val properties: String = "",
    val stock: Int = 0,
    val category: String = "",
    val image: String = "",
    val images: List<String> = emptyList()
)
