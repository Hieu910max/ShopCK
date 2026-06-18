package com.example.ck_fashionshopadmin.view.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ck_fashionshopadmin.model.Order
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.foundation.shape.CircleShape
class OrderDetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val orderId = intent.getStringExtra("orderId") ?: ""

        setContent {
            var customerName by remember {
                mutableStateOf("")
            }

            var phoneNumber by remember {
                mutableStateOf("")
            }
            var order by remember {
                mutableStateOf<Order?>(null)
            }

            LaunchedEffect(Unit) {

                FirebaseFirestore.getInstance()
                    .collection("orders")
                    .document(orderId)
                    .addSnapshotListener { value, error ->

                        if (error != null) {
                            return@addSnapshotListener
                        }

                        val data = value?.toObject(Order::class.java)

                        data?.documentId = value?.id ?: ""

                        order = data

                        data?.let { currentOrder ->

                            FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(currentOrder.userId)
                                .get()
                                .addOnSuccessListener { userDoc ->

                                    customerName =
                                        userDoc.getString("name") ?: ""

                                    phoneNumber =
                                        userDoc.getString("phone") ?: ""
                                }
                        }
                    }
            }

            order?.let {

                OrderDetailScreen(
                    order = it,
                    customerName = customerName,
                    phoneNumber = phoneNumber,
                    onBack = {
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun OrderDetailScreen(
    order: Order,
    customerName: String,
    phoneNumber: String,
    onBack: () -> Unit
){
    val db = FirebaseFirestore.getInstance()
    val buttonText = when (order.status) {

        "PENDING" -> "Xác nhận đơn"

        "CONFIRMED" -> "Bắt đầu giao hàng"

        "SHIPPING" -> "Hoàn thành đơn"

        else -> "Đã hoàn thành"
    }
    val statusColor = when (order.status) {

        "PENDING" -> Color(0xFFFF9800)

        "CONFIRMED" -> Color(0xFF2196F3)

        "SHIPPING" -> Color(0xFF9C27B0)

        "DELIVERED" -> Color(0xFF4CAF50)

        else -> Color.Red
    }
    val canCancel =
        order.status != "DELIVERED" &&
                order.status != "CANCELLED"
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F8F8))
            .verticalScroll(rememberScrollState())
    ) {

        // HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onBack) {

                Icon(Icons.Default.ArrowBack, null)
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Chi tiết đơn hàng",
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp)
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "#${order.id}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .background(
                            statusColor.copy(alpha = 0.15f),
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {

                    Text(
                        text = order.status,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                InfoRow("Người nhận", customerName)

                InfoRow("Số điện thoại", phoneNumber)
                InfoRow("Địa chỉ", order.shippingAddress)

                InfoRow("Thanh toán", order.paymentType)

                InfoRow("Trạng thái TT", order.paymentStatus)

                InfoRow(
                    "Tổng tiền",
                    "%,.0f đ".format(order.totalAmount)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Sản phẩm",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        order.items.forEach {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(18.dp)
            ) {

                Column(
                    modifier = Modifier.padding(14.dp)
                ) {

                    Text(
                        text = it.productName,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("Size: ${it.sizes}")

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Màu:",
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .background(
                                    Color(android.graphics.Color.parseColor(it.colors)),
                                    CircleShape
                                )
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(it.colors)
                    }

                    Text("SL: ${it.quantity}")
                }
            }
        }
        if (
            order.status != "DELIVERED" &&
            order.status != "CANCELLED"
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // UPDATE STATUS
                Button(
                    onClick = {

                        val newStatus = when (order.status) {

                            "PENDING" -> "CONFIRMED"

                            "CONFIRMED" -> "SHIPPING"

                            "SHIPPING" -> "DELIVERED"

                            else -> order.status

                        }

                        db.collection("orders")
                            .document(order.documentId)
                            .update(
                                "status",
                                newStatus
                            )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD81B60)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {

                    Text(
                        text = buttonText,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                // CANCEL BUTTON
                OutlinedButton(
                    onClick = {

                        db.collection("orders")
                            .document(order.documentId)
                            .update(
                                "status",
                                "CANCELLED"
                            )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.Red
                    )
                ) {

                    Text(
                        text = "Hủy đơn",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun InfoRow(
    title: String,
    value: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            text = title,
            color = Color.Gray
        )

        Text(
            text = value,
            fontWeight = FontWeight.SemiBold
        )
    }
}

