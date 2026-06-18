package com.example.ck_fashionshopadmin.client.service

import android.content.Context
import android.net.Uri
import com.example.ck_fashionshopadmin.client.service.VNPayConfig
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.TreeMap
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object VNPayHelper {

    fun createPaymentUrl(

        amount: Double,
        orderInfo: String,
        orderId: String
    ): String {

        val vnpParams =
            mutableMapOf<String, String>()

        val calendar =
            Calendar.getInstance(
                TimeZone.getTimeZone("GMT+7")
            )

        val formatter =
            SimpleDateFormat(
                "yyyyMMddHHmmss",
                Locale.US
            )

        val createDate =
            formatter.format(calendar.time)

        calendar.add(Calendar.MINUTE, 15)

        val expireDate =
            formatter.format(calendar.time)

        ////////////////// PARAMS //////////////////

        vnpParams["vnp_Version"] = "2.1.0"

        vnpParams["vnp_Command"] = "pay"

        vnpParams["vnp_TmnCode"] =
            VNPayConfig.VNPAY_TMN_CODE

        vnpParams["vnp_Amount"] =
            (amount * 100).toLong().toString()

        vnpParams["vnp_CreateDate"] =
            createDate

        vnpParams["vnp_ExpireDate"] =
            expireDate

        vnpParams["vnp_CurrCode"] = "VND"

        vnpParams["vnp_IpAddr"] = "127.0.0.1"

        vnpParams["vnp_Locale"] = "vn"

        vnpParams["vnp_OrderInfo"] =
            orderInfo

        vnpParams["vnp_OrderType"] =
            "other"

        // IMPORTANT
        vnpParams["vnp_ReturnUrl"] =
            VNPayConfig.RETURN_URL

        // IMPORTANT
        vnpParams["vnp_TxnRef"] =
            orderId

        ////////////////// SORT //////////////////

        val sortedParams =
            TreeMap(vnpParams)

        val hashData =
            StringBuilder()

        val query =
            StringBuilder()

        val iterator =
            sortedParams.entries.iterator()

        while (iterator.hasNext()) {

            val entry = iterator.next()

            val encodedKey =
                URLEncoder.encode(
                    entry.key,
                    StandardCharsets.UTF_8.toString()
                )

            val encodedValue =
                URLEncoder.encode(
                    entry.value,
                    StandardCharsets.UTF_8.toString()
                )

            hashData.append(entry.key)
                .append("=")
                .append(encodedValue)

            query.append(encodedKey)
                .append("=")
                .append(encodedValue)

            if (iterator.hasNext()) {

                hashData.append("&")

                query.append("&")
            }
        }

        ////////////////// HASH //////////////////

        val secureHash =
            hmacSHA512(
                VNPayConfig.VNPAY_HASH_SECRET,
                hashData.toString()
            )

        query.append("&vnp_SecureHash=")
            .append(secureHash)

        return VNPayConfig.VNPAY_URL +
                "?" +
                query.toString()
    }

    private fun hmacSHA512(
        key: String,
        data: String
    ): String {

        val hmac512 =
            Mac.getInstance("HmacSHA512")

        val secretKey =
            SecretKeySpec(
                key.toByteArray(),
                "HmacSHA512"
            )

        hmac512.init(secretKey)

        val bytes =
            hmac512.doFinal(
                data.toByteArray()
            )

        return bytes.joinToString("") {
            "%02x".format(it)
        }
    }

    fun handlePaymentResult(
        uri: Uri
    ): PaymentResult {

        val responseCode =
            uri.getQueryParameter(
                "vnp_ResponseCode"
            )

        val transactionId =
            uri.getQueryParameter(
                "vnp_TransactionNo"
            ) ?: ""

        val orderId =
            uri.getQueryParameter(
                "vnp_TxnRef"
            ) ?: ""

        return if (
            responseCode == "00"
        ) {

            PaymentResult.Success(
                transactionId = transactionId,
                orderId = orderId
            )

        } else {

            PaymentResult.Failed(
                "Thanh toán thất bại"
            )
        }
    }
}

sealed class PaymentResult {

    data class Success(
        val transactionId: String,
        val orderId: String
    ) : PaymentResult()

    data class Failed(
        val message: String
    ) : PaymentResult()
}