package com.example.ck_fashionshopadmin.model

data class OrderItemModel(

    val id: String = "",

    val productId: Int = 0,

    val productName: String = "",

    val productImage: String = "",

    val productBrand: String = "",

    val colors: String = "",

    val sizes: String = "",

    val quantity: Int = 0,

    val price: Double = 0.0
)