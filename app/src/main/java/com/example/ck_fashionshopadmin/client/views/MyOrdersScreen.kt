package com.example.ck_fashionshopadmin.client.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.example.ck_fashionshopadmin.model.Order
import com.example.ck_fashionshopadmin.model.OrderStatus
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.example.ck_fashionshopadmin.controller.CartController
import com.example.ck_fashionshopadmin.model.Product
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyOrdersScreen(
    navController: NavController,
    cartController: CartController,
    orderController: OrderController = OrderController()
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var orders by remember {
        mutableStateOf<List<Order>>(emptyList())
    }

    var selectedStatus by remember {
        mutableStateOf(OrderStatus.PENDING)
    }

    var loading by remember {
        mutableStateOf(true)
    }

    ////////////////// LOAD ORDERS //////////////////

    LaunchedEffect(Unit) {

        orderController.getUserOrders(

            onSuccess = {

                orders = it
                loading = false
            },

            onError = {

                loading = false
            }
        )
    }

    ////////////////// FILTER //////////////////

    val filteredOrders = orders.filter {
        it.status == selectedStatus.name
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("My Orders")
                },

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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(padding)
        ) {

            ////////////////// STATUS TAB //////////////////

            ScrollableTabRow(
                selectedTabIndex = selectedStatus.ordinal,
                containerColor = Color.White,
                contentColor = PrimaryPink2,
                edgePadding = 0.dp
            ) {

                OrderStatus.entries.forEach { status ->

                    Tab(
                        selected = selectedStatus == status,

                        onClick = {
                            selectedStatus = status
                        },

                        text = {

                            Text(
                                text = status.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                }
            }

            ////////////////// CONTENT //////////////////

            if (loading) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator()
                }

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp)
                ) {

                    items(filteredOrders) { order ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp) .clickable {

                                    navController.navigate(
                                        "order_tracking/${order.id}"
                                    )
                                },

                            shape = RoundedCornerShape(18.dp),

                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(14.dp)
                            ) {

                                ////////////////// HEADER //////////////////

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.SpaceBetween
                                ) {

                                    Text(
                                        text = "Order #${order.id.take(8)}",
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        text = order.status,
                                        color = PrimaryPink2,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))


                                ////////////////// PRODUCTS //////////////////

                                order.items.forEach { item ->

                                    Row(
                                        modifier = Modifier.fillMaxWidth()
                                    ) {

                                        AsyncImage(
                                            model = item.productImage,
                                            contentDescription = null,

                                            modifier = Modifier
                                                .size(90.dp)
                                                .clip(
                                                    RoundedCornerShape(14.dp)
                                                ),

                                            contentScale =
                                                ContentScale.Crop
                                        )

                                        Spacer(
                                            modifier = Modifier.width(12.dp)
                                        )

                                        Column(
                                            modifier = Modifier.weight(1f)
                                        ) {

                                            Text(
                                                text = item.productName,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2
                                            )

                                            Spacer(
                                                modifier = Modifier.height(4.dp)
                                            )

                                            Text(
                                                text =
                                                    "Size: ${item.sizes}",
                                                color = Color.Gray
                                            )

                                            Text(
                                                text =
                                                    "Color: ${item.colors}",
                                                color = Color.Gray
                                            )

                                            Text(
                                                text =
                                                    "x${item.quantity}",
                                                color = Color.Gray
                                            )

                                            Spacer(
                                                modifier = Modifier.height(6.dp)
                                            )

                                            Text(
                                                text =
                                                    "%,.0f đ".format(
                                                        item.productPrice
                                                    ),

                                                color = PrimaryPink2,

                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(
                                        modifier = Modifier.height(12.dp)
                                    )
                                }

                                Divider()

                                Spacer(modifier = Modifier.height(12.dp))

                                ////////////////// TOTAL //////////////////

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.SpaceBetween,
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    Text(
                                        text = "Total",
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        text =
                                            "%,.0f đ".format(order.totalAmount),

                                        color = PrimaryPink2,

                                        fontSize = 18.sp,

                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                ////////////////// BUTTON //////////////////

                                if (order.status == OrderStatus.PENDING.name) {

                                    Button(

                                        onClick = {

                                            scope.launch {

                                                orderController.updateOrderStatus(

                                                    orderId = order.id,

                                                    newStatus = OrderStatus.CANCELLED,

                                                    onSuccess = {

                                                        orders = orders.map {
                                                            if (it.id == order.id)
                                                                it.copy(status = OrderStatus.CANCELLED.name)
                                                            else it
                                                        }

                                                        selectedStatus = OrderStatus.CANCELLED
                                                    },

                                                    onError = {

                                                    }
                                                )
                                            }
                                        },

                                        modifier = Modifier.fillMaxWidth(),

                                        shape = RoundedCornerShape(14.dp),

                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = PrimaryPink2
                                        )
                                    ) {

                                        Text("Cancel Order")
                                    }

                                }
                                /////////////////////////////////////////////////////////
// DELIVERED BUTTONS
/////////////////////////////////////////////////////////

                                if (order.status == OrderStatus.DELIVERED.name) {

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {

                                        /////////////////////////////////////////////
                                        // BUY AGAIN
                                        /////////////////////////////////////////////

                                        OutlinedButton(

                                            onClick = {

                                                order.items.forEach { item ->

                                                    cartController.addOrderItemToCart(
                                                        item = item,

                                                        onSuccess = {

                                                        },

                                                        onError = {

                                                        }
                                                    )
                                                }

                                                Toast.makeText(
                                                    context,
                                                    "Đã thêm vào giỏ hàng",
                                                    Toast.LENGTH_SHORT
                                                ).show()

                                                navController.navigate("cart")
                                            },

                                            modifier = Modifier.weight(1f),

                                            shape = RoundedCornerShape(14.dp)
                                        ) {

                                            Text("Mua lại")
                                        }

                                        /////////////////////////////////////////////
                                        // REVIEW
                                        /////////////////////////////////////////////

                                        Button(

                                            onClick = {

                                                val firstItem = order.items.firstOrNull()

                                                if (firstItem != null) {

                                                    navController.navigate(
                                                        "product_detail/${firstItem.productId}"
                                                    )
                                                }
                                            },
                                            modifier = Modifier.weight(1f),

                                            shape = RoundedCornerShape(14.dp),

                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = PrimaryPink2
                                            )
                                        ) {

                                            Text("Đánh giá")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}