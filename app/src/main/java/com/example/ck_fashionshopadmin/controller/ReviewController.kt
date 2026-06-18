package com.example.ck_fashionshopadmin.controller

import android.util.Log
import com.example.ck_fashionshopadmin.model.Review
import com.google.firebase.firestore.FirebaseFirestore

class ReviewController {

    private val db = FirebaseFirestore.getInstance()

    fun addReview(
        review: Review,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val doc = db.collection("reviews").document()
        val reviewWithId = review.copy(id = doc.id)
        
        doc.set(reviewWithId)
            .addOnSuccessListener {
                Log.d("ReviewController", "Gửi review thành công")
                updateProductAverageRating(review.productId)
                onSuccess()
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Lỗi kết nối Firebase")
            }
    }

    private fun updateProductAverageRating(productId: Long) {
        db.collection("reviews")
            .whereEqualTo("productId", productId)
            .get()
            .addOnSuccessListener { snapshot ->
                val reviews = snapshot.documents.mapNotNull { it.toObject(Review::class.java) }
                if (reviews.isNotEmpty()) {
                    val avg = reviews.map { it.rating }.average().toDouble()
                    
                    // 🔥 Tìm đúng document sản phẩm để cập nhật
                    db.collection("products")
                        .whereEqualTo("id", productId)
                        .get()
                        .addOnSuccessListener { productSnapshot ->
                            if (!productSnapshot.isEmpty) {
                                val docId = productSnapshot.documents[0].id
                                db.collection("products")
                                    .document(docId)
                                    .update("rating", avg)
                                    .addOnSuccessListener {
                                        Log.d("ReviewController", "Cập nhật sao thành công: $avg")
                                    }
                            }
                        }
                }
            }
    }

    fun getReviews(
        productId: Long,
        onResult: (List<Review>) -> Unit
    ) {
        db.collection("reviews")
            .whereEqualTo("productId", productId)
            .addSnapshotListener { value, error ->
                if (error != null) return@addSnapshotListener
                if (value != null) {
                    val list = value.documents.mapNotNull { it.toObject(Review::class.java) }
                    onResult(list)
                }
            }
    }
}
