package com.example.ck_fashionshopadmin.client

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.content.Intent
import android.net.Uri

import android.widget.Toast

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.example.ck_fashionshopadmin.controller.OrderController
import com.example.ck_fashionshopadmin.model.OrderStatus
import com.example.ck_fashionshopadmin.client.service.PaymentResult
import com.example.ck_fashionshopadmin.client.service.VNPayHelper
import kotlinx.coroutines.launch
import com.example.ck_fashionshopadmin.controller.CartController

class TestClientActivity : ComponentActivity() {

    private val orderController = OrderController()
    private val cartController = CartController()

    // Quản lý route để AppNavigator có thể chuyển màn hình khi thanh toán xong
    private var currentRoute by mutableStateOf("welcome")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        handleVNPayResult(intent)

        setContent {
            AppNavigator(startRoute = currentRoute)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        setIntent(intent)

        handleVNPayResult(intent)
    }

    private fun handleVNPayResult(intent: Intent?) {
        val data: Uri? = intent?.data
        if (data != null && data.scheme == "ck_fashionshopadmin") {
            when (val result = VNPayHelper.handlePaymentResult(data)) {
                is PaymentResult.Success -> {
                    lifecycleScope.launch {
                        updateDatabaseOnSuccess(result)
                    }
                }
                is PaymentResult.Failed -> {
                    Toast.makeText(this, "Thanh toán thất bại: ${result.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private suspend fun updateDatabaseOnSuccess(result: PaymentResult.Success) {
        try {
            // 1. Cập nhật trạng thái thanh toán
            orderController.updateOrderPaymentStatus(
                orderId = result.orderId,
                status = "PAID",
                transactionId = result.transactionId
            )

            // 2. Xác nhận đơn hàng
            orderController.updateOrderStatus(
                orderId = result.orderId,
                newStatus = OrderStatus.CONFIRMED,
                onSuccess = {
                    // 3. Xóa giỏ hàng
                    cartController.clearCart()

                    // 4. FIX: Truyền mã đơn hàng vào route để điều hướng đúng
                    currentRoute = "payment_success/${result.orderId}"
                },
                onError = {
                    Toast.makeText(this, "Lỗi cập nhật đơn hàng: $it", Toast.LENGTH_LONG).show()
                }
            )
        } catch (e: Exception) {
            Toast.makeText(this, "Lỗi hệ thống: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
