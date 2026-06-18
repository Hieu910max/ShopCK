package com.example.ck_fashionshopadmin.model

data class CartItem(
    val id: String = "",
    val productId: Long = 0L, // ✅ Long chuẩn
    val productName: String = "",
    val productImage: String = "",
    val productPrice: Double = 0.0,
    val productBrand: String = "",
    val quantity: Int = 1,
    val sizes: String = "",
    val colors: String = "",
    val userId: String = "",
    val color: String = "",
    var isSelected: Boolean = false
) {
    // Firestore cần constructor rỗng
    constructor() : this(
        id = "",
        productId = 0L, // ✅ FIX CHỖ NÀY
        productName = "",
        productImage = "",
        productPrice = 0.0,
        productBrand = "",
        quantity = 1,
        sizes = "",
        colors = "",
        userId = ""
    )
}