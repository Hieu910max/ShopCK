package com.example.ck_fashionshopadmin.model

data class Coupon(

    val id: String = "",

    val title: String = "",

    val discountPercent: Int = 0,

    val expiredAt: Long = 0L,

    val active: Boolean = true
)