package com.example.ck_fashionshopadmin.client.service

object VNPayConfig {

    // Sandbox
    const val VNPAY_TMN_CODE =
        "TH8HSEKL"

    const val VNPAY_HASH_SECRET =
        "2L23DBLMPK55ESRQJBWPNSOJ9H5HAAGR"

    const val VNPAY_URL =
        "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html"

    // Deep Link
    const val RETURN_URL =
        "ckfashionshopadmin://payment_result"

    const val VERSION = "2.1.0"

    const val COMMAND = "pay"

    const val CURR_CODE = "VND"

    const val LOCALE = "vn"

    const val ORDER_TYPE = "other"

    const val STATUS_SUCCESS = "00"
}