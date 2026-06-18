package com.example.ck_fashionshopadmin

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.example.ck_fashionshopadmin.client.AppNavigator
import com.example.ck_fashionshopadmin.client.service.PaymentResult
import com.example.ck_fashionshopadmin.client.service.VNPayHelper
import com.example.ck_fashionshopadmin.controller.CartController
import com.example.ck_fashionshopadmin.controller.OrderController
import com.example.ck_fashionshopadmin.model.Order
import com.example.ck_fashionshopadmin.model.OrderStatus
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.example.ck_fashionshopadmin.firebase.FirebaseHelper
class MainActivity : ComponentActivity() {

    private val orderController = OrderController()
    private val cartController = CartController()

    private var currentRoute by mutableStateOf("welcome")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleVNPayResult(intent)
        val auth = FirebaseHelper.auth
        val db = FirebaseHelper.db
        Toast.makeText(this, "Firebase OK", Toast.LENGTH_SHORT).show()

        val testData = hashMapOf(
            "name" to "test",
            "role" to "admin"
        )

        db.collection("test")
            .add(testData)
            .addOnSuccessListener {
                Toast.makeText(this, "Firestore OK", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Firestore FAIL", Toast.LENGTH_SHORT).show()
            }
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
        val uri = intent?.data ?: return
        val result = VNPayHelper.handlePaymentResult(uri)
        when (result) {
            is PaymentResult.Success -> {
                lifecycleScope.launch {
                    updateDatabaseOnSuccess(result)
                }
            }
            is PaymentResult.Failed -> {
                Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
            }
        }
    }



    private suspend fun updateDatabaseOnSuccess(result: PaymentResult.Success) {
        try {
            // 1. Lấy thông tin đơn hàng trước khi update để biết danh sách sản phẩm
            val db = FirebaseFirestore.getInstance()
            val orderDoc = db.collection("orders").document(result.orderId).get().await()
            val order = orderDoc.toObject(Order::class.java)

            // 2. Cập nhật trạng thái thanh toán
            orderController.updateOrderPaymentStatus(
                orderId = result.orderId,
                status = "PAID",
                transactionId = result.transactionId
            )

            // 3. Cập nhật trạng thái đơn hàng
            orderController.updateOrderStatus(
                orderId = result.orderId,
                newStatus = OrderStatus.CONFIRMED,
                onSuccess = {
                    // 🔥 GIẢI QUYẾT VẤN ĐỀ GIỎ HÀNG:
                    // Chỉ xóa những sản phẩm có trong đơn hàng này ra khỏi giỏ hàng
                    order?.items?.forEach { item ->
                        // item.id là ID của document trong collection "carts"
                        cartController.removeCartItem(item.id)
                    }

                    currentRoute = "payment_success?orderId=${result.orderId}"
                    Toast.makeText(this, "Thanh toán thành công", Toast.LENGTH_SHORT).show()
                },
                onError = {
                    Toast.makeText(this, "Lỗi cập nhật: $it", Toast.LENGTH_LONG).show()
                }
            )
        } catch (e: Exception) {
            Log.e("PAYMENT_DEBUG", "System Error: ${e.message}")
        }
    }
}
