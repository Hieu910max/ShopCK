package com.example.ck_fashionshopadmin.view.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ck_fashionshopadmin.controller.OrderController
import com.example.ck_fashionshopadmin.model.Order
import com.example.ck_fashionshopadmin.view.components.OrderItem
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
class OrderActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val context = LocalContext.current
            val controller = OrderController()

            var orders by remember {
                mutableStateOf(listOf<Order>())
            }

            var searchText by remember {
                mutableStateOf("")
            }

            var selectedStatus by remember {
                mutableStateOf("Tất cả")
            }

            val statuses = listOf(
                "Tất cả",
                "PENDING",
                "CONFIRMED",
                "SHIPPING",
                "DELIVERED",
                "CANCELLED"
            )

            DisposableEffect(Unit) {

                val listener = controller.listenOrders(
                    onChange = {
                        orders = it
                    },
                    onError = {
                        println(it)
                    }
                )

                onDispose {
                    listener.remove()
                }
            }

            val filteredOrders = orders.filter {

                val matchSearch =
                    it.id.contains(searchText, true)

                val matchStatus =
                    selectedStatus == "Tất cả" ||
                            it.status.equals(selectedStatus, true)

                matchSearch && matchStatus
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8F8F8))
            ) {

                // HEADER
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = 18.dp,
                            start = 16.dp,
                            end = 16.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(
                                Color.White,
                                CircleShape
                            )
                            .clickable {
                                finish()
                            },
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = null
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {

                        Text(
                            text = "Quản lý đơn hàng",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Theo dõi & xử lý đơn hàng",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // SEARCH
                OutlinedTextField(
                    value = searchText,
                    onValueChange = {
                        searchText = it
                    },
                    placeholder = {
                        Text("Tìm mã đơn hàng...")
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, null)
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFD81B60),
                        unfocusedBorderColor = Color.LightGray
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // FILTER
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {

                    items(statuses) { status ->

                        val isSelected =
                            selectedStatus == status

                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected)
                                        Color(0xFFFCE4EC)
                                    else
                                        Color.White,
                                    RoundedCornerShape(50)
                                )
                                .clickable {
                                    selectedStatus = status
                                }
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 10.dp
                                )
                        ) {

                            Text(
                                text = status,
                                color =
                                    if (isSelected)
                                        Color(0xFFD81B60)
                                    else
                                        Color.Gray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // LIST
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    )
                ) {



                    items(filteredOrders) { order ->

                        OrderItem(
                            order = order,
                            onClick = {

                                val intent = Intent(
                                    context,
                                    OrderDetailActivity::class.java
                                )

                                intent.putExtra("orderId", order.id)

                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }
        }
    }
}