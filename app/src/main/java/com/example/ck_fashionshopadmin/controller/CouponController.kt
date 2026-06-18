package com.example.ck_fashionshopadmin.controller

import com.example.ck_fashionshopadmin.model.Coupon
import com.google.firebase.firestore.FirebaseFirestore

class CouponController {

    private val db =
        FirebaseFirestore.getInstance()

    fun loadCoupons(

        onResult: (List<Coupon>) -> Unit
    ) {

        db.collection("coupons")
            .get()
            .addOnSuccessListener { result ->

                val coupons =
                    mutableListOf<Coupon>()

                result.documents.forEach { doc ->

                    coupons.add(

                        Coupon(

                            id = doc.id,

                            title =
                                doc.getString("title") ?: "",

                            discountPercent =
                                (doc.getLong("discountPercent")
                                    ?: 0L).toInt(),

                            expiredAt =
                                doc.getLong("expiredAt")
                                    ?: 0L,

                            active =
                                doc.getBoolean("active")
                                    ?: true
                        )
                    )
                }

                onResult(coupons)
            }
    }
    fun addCoupon(

        title: String,

        discountPercent: Int,

        expiredAt: Long,

        onSuccess: () -> Unit
    ) {

        val data = hashMapOf(

            "title" to title,

            "discountPercent" to discountPercent,

            "expiredAt" to expiredAt,

            "active" to true
        )

        db.collection("coupons")
            .add(data)
            .addOnSuccessListener {

                onSuccess()
            }
    }
    fun updateCouponStatus(

        couponId: String,

        active: Boolean
    ) {

        db.collection("coupons")
            .document(couponId)
            .update(

                "active",
                active
            )
    }
    fun deleteCoupon(

        couponId: String,

        onSuccess: () -> Unit
    ) {

        db.collection("coupons")
            .document(couponId)
            .delete()
            .addOnSuccessListener {

                onSuccess()
            }
    }
}