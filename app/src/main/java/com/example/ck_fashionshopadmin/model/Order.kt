package com.example.ck_fashionshopadmin.model

data class Order(
    val customerName: String = "",
    val phoneNumber: String = "",
    var documentId: String = "",
    val id: String = "",

    val userId: String = "",

    val items: List<CartItem> = emptyList(),

    val totalAmount: Double = 0.0,

    val status: String = OrderStatus.PENDING.name,

    val paymentType: String = "COD",        // COD / ONLINE

    val paymentGateway: String = "",        // VNPay / Momo / ZaloPay

    val paymentStatus: String = "UNPAID",   // UNPAID / PAID

    val transactionId: String = "",
    val createdAt: Long = System.currentTimeMillis(),

    val updatedAt: Long = System.currentTimeMillis(),

    val shippingAddress: String = "",

    val trackingNumber: String = "",
    // USER
    val month: Int = 0,

    val year: Int = 0,

    val date: String = "",

    val estimatedDeliveryTime: Long? = null
)