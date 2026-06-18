package com.example.ck_fashionshopadmin.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class Product(
    @DocumentId
    var docId: String = "", // 🔥 ID thực sự của Document trên Firestore

    var id: Long = 0,

    var name: String = "",

    var brand: String = "",

    var description: String = "",

    var price: Double = 0.0,

    var quantity: Int = 0,

    var loai: Long = 0,
    val category: String = "",
    var sizes: List<String> = emptyList(),

    var colors: List<String> = emptyList(),

    var images: List<String> = emptyList(),

    var rating: Double = 0.0,

    //var reviews: List<String> = emptyList(),
    val reviews: List<Review> = listOf(),

    var createdAt: Timestamp? = null
)