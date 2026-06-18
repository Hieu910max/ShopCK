package com.example.ck_fashionshopadmin.model

data class OrderStatusStats(

    val pending: Int = 0,

    val confirmed: Int = 0,

    val shipping: Int = 0,

    val delivered: Int = 0,

    val cancelled: Int = 0
)