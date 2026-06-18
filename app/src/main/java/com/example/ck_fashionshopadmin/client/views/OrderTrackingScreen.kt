package com.example.ck_fashionshopadmin.client.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.ck_fashionshopadmin.controller.OrderController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderTrackingScreen(
    orderId: String,
    navController: NavController,
    orderController: OrderController = OrderController()
) {

    val currentOrder by
    orderController.currentOrder.collectAsState()

    ////////////////// LOAD REALTIME ORDER //////////////////

    LaunchedEffect(Unit) {

        orderController.listenToOrderStatus(orderId)
    }

    Scaffold(

        containerColor = Color(0xFFFFF6F9),

        topBar = {

            TopAppBar(

                title = {
                    Text(
                        "Theo dõi đơn hàng",
                        fontWeight = FontWeight.Bold
                    )
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFFF6F9)
                ),

                navigationIcon = {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {

                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = null
                        )
                    }
                }
            )
        }

    ) { padding ->

        currentOrder?.let { order ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {

                ////////////////// ORDER INFO //////////////////

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {

                        Text(
                            text = "Mã đơn hàng",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = order.id,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Tổng tiền",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "%,.0f đ".format(order.totalAmount),
                            color = PrimaryPink2,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                ////////////////// PRODUCTS //////////////////

                Text(
                    text = "Sản phẩm",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                order.items.forEach { item ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),

                        shape = RoundedCornerShape(20.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {

                        Row(
                            modifier = Modifier.padding(14.dp)
                        ) {

                            AsyncImage(
                                model = item.productImage,
                                contentDescription = null,

                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(RoundedCornerShape(16.dp)),

                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = item.productName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    maxLines = 2
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Size: ${item.sizes}",
                                    color = Color.Gray
                                )

                                Text(
                                    text = "Màu: ${item.colors}",
                                    color = Color.Gray
                                )

                                Text(
                                    text = "Số lượng: ${item.quantity}",
                                    color = Color.Gray
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "%,.0f đ".format(item.productPrice),
                                    color = PrimaryPink2,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                ////////////////// TRACKING //////////////////

                Text(
                    text = "Trạng thái đơn hàng",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                OrderTrackingItem(
                    title = "Đơn hàng đã đặt",
                    active = true
                )

                OrderTrackingItem(
                    title = "Đơn hàng đã xác nhận",
                    active =
                        order.status == "CONFIRMED" ||
                                order.status == "SHIPPING" ||
                                order.status == "DELIVERED"
                )

                OrderTrackingItem(
                    title = "Đơn hàng đang giao",
                    active =
                        order.status == "SHIPPING" ||
                                order.status == "DELIVERED"
                )

                OrderTrackingItem(
                    title = "Giao hàng thành công",
                    active =
                        order.status == "DELIVERED"
                )

                ////////////////// CANCEL //////////////////

                if (order.status == "CANCELLED") {

                    Spacer(modifier = Modifier.height(20.dp))

                    Card(
                        shape = RoundedCornerShape(18.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFEBEE)
                        )
                    ) {

                        Text(
                            text = "❌ Đơn hàng đã bị hủy",

                            color = Color.Red,

                            fontWeight = FontWeight.Bold,

                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

//////////////////////////////////////////////////////////
// TRACKING ITEM
//////////////////////////////////////////////////////////

@Composable
fun OrderTrackingItem(
    title: String,
    active: Boolean
) {

    Row(
        modifier = Modifier.padding(bottom = 28.dp),
        verticalAlignment = Alignment.Top
    ) {

        ////////////////// LEFT //////////////////

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(
                        if (active)
                            PrimaryPink2
                        else
                            Color.LightGray,

                        CircleShape
                    ),

                contentAlignment = Alignment.Center
            ) {

                if (active) {

                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(40.dp)
                    .background(
                        if (active)
                            PrimaryPink2.copy(alpha = 0.4f)
                        else
                            Color.LightGray.copy(alpha = 0.5f)
                    )
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        ////////////////// RIGHT //////////////////

        Column {

            Text(
                text = title,

                color =
                    if (active)
                        Color.Black
                    else
                        Color.Gray,

                fontWeight =
                    if (active)
                        FontWeight.Bold
                    else
                        FontWeight.Normal,

                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text =
                    if (active)
                        "Đã hoàn thành"
                    else
                        "Đang chờ xử lý",

                color = Color.Gray,
                fontSize = 13.sp
            )
        }
    }
}