package com.example.ck_fashionshopadmin.model

data class Review(
    val id: String = "",
    val productId: Long = 0L,
    val userId: String = "",
    val userName: String = "",
    val userAvatar: String = "",

    val rating: Float = 0f,
    val comment: String = "",

    // 🔥 Sửa từ imagesUrl thành imageUrls để khớp 100% với Firestore
    val imageUrls: List<String> = emptyList(),
    
    val createdAt: Long = System.currentTimeMillis(),
)
