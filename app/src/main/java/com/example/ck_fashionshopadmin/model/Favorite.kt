package com.example.ck_fashionshopadmin.model



data class Favorite(

    val id: String = "",

    val userId: String = "",

    val productId: Long = 0,

    val productName: String = "",

    val productPrice: Double = 0.0,

    val productImage: String = ""
)