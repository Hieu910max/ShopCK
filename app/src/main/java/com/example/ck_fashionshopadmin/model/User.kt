package com.example.ck_fashionshopadmin.model

data class User(

    var documentId: String = "",

    var id: String = "",

    var name: String = "",

    var email: String = "",

    var phone: String = "",

    var address: String = "",

    var photoUrl: String = "",

    var role: String = "user",

    var status: String = "active",

    var totalOrders: Int = 0,
    var totalSpent: Double = 0.0,



    var createdAt: Long = 0L

)