package com.example.ck_fashionshopadmin.view.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ck_fashionshopadmin.R
import androidx.compose.material.icons.filled.Image
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import androidx.compose.runtime.*
import com.google.firebase.firestore.FirebaseFirestore
import com.example.ck_fashionshopadmin.view.activity.OrderActivity
import com.example.ck_fashionshopadmin.view.activity.UserActivity
import com.example.ck_fashionshopadmin.view.activity.PromotionActivity
import androidx.compose.ui.platform.LocalContext
import com.example.ck_fashionshopadmin.view.activity.StatisticsActivity
class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DashboardScreen()
        }
    }
}

@Composable
fun DashboardScreen() {
    val db = FirebaseFirestore.getInstance()

    var productCount by remember {
        mutableStateOf(0)
    }
    var userCount by remember {
        mutableStateOf(0)
    }

    var orderCount by remember {
        mutableStateOf(0)
    }

    var revenue by remember {
        mutableStateOf(0.0)
    }

    var pendingOrders by remember {
        mutableStateOf(0)
    }
    LaunchedEffect(Unit) {

        db.collection("products")
            .addSnapshotListener { value, error ->

                if (error != null) {
                    return@addSnapshotListener
                }

                productCount = value?.size() ?: 0
                db.collection("users")
                    .addSnapshotListener { value, error ->

                        if (error != null) {
                            return@addSnapshotListener
                        }

                        userCount = value?.size() ?: 0
                    }
                db.collection("orders")
                    .addSnapshotListener { value, error ->

                        if (error != null) {
                            return@addSnapshotListener
                        }

                        val orders = value?.documents ?: emptyList()

                        orderCount = orders.size

                        revenue = orders.sumOf {

                            it.getDouble("totalAmount") ?: 0.0
                        }

                        pendingOrders = orders.count {

                            it.getString("status") == "PENDING"
                        }
                    }
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFF8EDEE), Color(0xFFFFFFFF))
                )
            )
    ) {

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item { HeaderSection() }

            item {
                StatsCard(
                    productCount = productCount,
                    userCount = userCount,
                    orderCount = orderCount,
                    revenue = revenue,
                    pendingOrders = pendingOrders
                )
            }

            item {
                Text(
                    "Quản lý hệ thống",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item { ManagementGrid() }


        }
    }
}

@Composable
fun HeaderSection() {

    Box {
        Column {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Icon(Icons.Default.Menu, null)

                Row(verticalAlignment = Alignment.CenterVertically) {

                    Box {
                        Icon(Icons.Default.Notifications, null)

                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(Color.Red, RoundedCornerShape(50))
                                .align(Alignment.TopEnd)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Icon(Icons.Default.AccountCircle, null)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                "Xin chào, Admin! 👋",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Chúc bạn một ngày làm việc hiệu quả!",
                color = Color.Gray
            )
        }


    }
}

@Composable
fun StatsCard(
    productCount: Int,
    userCount: Int,
    orderCount: Int,
    revenue: Double,
    pendingOrders: Int
){
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(Color.White),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Tổng quan", fontWeight = FontWeight.Bold)


            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                StatItem(
                    productCount.toString(),
                    "Sản phẩm",
                    Color(0xFFFF6F91),
                    Icons.Default.ShoppingBag
                )
                StatItem(
                    orderCount.toString(),
                    "Đơn hàng",
                    Color(0xFF845EC2),
                    Icons.Default.Inventory
                )
                StatItem(
                    userCount.toString(),
                    "Người dùng",
                    Color(0xFF00C9A7),
                    Icons.Default.Group
                )
                StatItem(
                    "%,.0f".format(revenue),
                    "Doanh thu",
                    Color(0xFFFF9671),
                    Icons.Default.BarChart
                )
            }
        }
    }
}

@Composable
fun StatItem(value: String, label: String, color: Color, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(value, fontWeight = FontWeight.Bold)

        Text(label, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun ManagementGrid() {

    val items = listOf(
        listOf("Quản lý sản phẩm", "Thêm, sửa, xóa và\nquản lý sản phẩm", Icons.Default.ShoppingBag, Color(0xFFFF6F91)),
        listOf("Quản lý đơn hàng", "Xem và xử lý\nđơn hàng", Icons.Default.Inventory, Color(0xFF845EC2)),
        listOf("QL người dùng", "Quản lý tài khoản\nphân quyền", Icons.Default.Person, Color(0xFF00C9A7)),
        listOf("Khuyến mãi", "Tạo và quản lý\nchương trình giảm giá", Icons.Default.CardGiftcard, Color(0xFFFF9671)),
        listOf("Thống kê", "Xem báo cáo và thống kê chi tiết", Icons.Default.BarChart, Color(0xFF64B5F6))
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.height(460.dp), // tăng chiều cao
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        itemsIndexed(
            items,
            span = { index, _ ->
                if (index == items.lastIndex) {
                    GridItemSpan(2) // 🔥 item cuối full width
                } else {
                    GridItemSpan(1)
                }
            }
        ) { index, item ->

            if (index == items.lastIndex) {
                StatisticBigCard() // card to
            } else {
                ManagementCard(
                    item[0] as String,
                    item[1] as String,
                    item[2] as ImageVector,
                    item[3] as Color
                )
            }
        }
    }
}

@Composable
fun ManagementCard(title: String, desc: String, icon: ImageVector, color: Color) {

    val context = LocalContext.current

    Card(
        modifier = Modifier.clickable {

            when (title) {

                "Quản lý sản phẩm" -> {
                    val intent = Intent(context, ProductActivity::class.java)
                    context.startActivity(intent)
                }

                "Quản lý đơn hàng" -> {
                    val intent = Intent(context, OrderActivity::class.java)
                    context.startActivity(intent)
                }
                "QL người dùng" -> {

                    val intent = Intent(context, UserActivity::class.java)
                    context.startActivity(intent)
                }
                "Khuyến mãi" -> {

                    val intent =
                        Intent(
                            context,
                            PromotionActivity::class.java
                        )

                    context.startActivity(intent)
                }
            }
        },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(Color.White),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {

        Box(
            modifier = Modifier
                .height(150.dp)
                .padding(16.dp)
        ) {

            // 🔥 CONTENT BÊN TRÁI
            Column(
                modifier = Modifier.fillMaxSize()
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {

                Row(verticalAlignment = Alignment.CenterVertically) {

                    Box(
                        modifier = Modifier
                            .size(55.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(color, color.copy(alpha = 0.6f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, null, tint = Color.White)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f) // 🔥 FIX QUAN TRỌNG
                            .fillMaxWidth() // 🔥 THÊM DÒNG NÀY
                    ) {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 2
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(3.dp)
                                .background(color, RoundedCornerShape(10.dp))
                        )
                    }
                }

                Text(
                    desc,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    maxLines = 2, // 🔥 giới hạn 2 dòng
                    lineHeight = 16.sp // 🔥 nhìn gọn hơn
                )
            }

            // 🔥 NÚT ">" BÊN PHẢI
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(36.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = color
                )
            }
        }
    }
}

@Composable
fun StatisticBigCard() {
    val context = LocalContext.current
    Card(
        modifier = Modifier.clickable {

            val intent = Intent(
                context,
                StatisticsActivity::class.java
            )

            context.startActivity(intent)
        },

        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(Color.White),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {

            // 🔥 WAVE BACKGROUND (chuẩn xịn)
            Canvas(
                modifier = Modifier
                    .matchParentSize()
            ) {
                val width = size.width
                val height = size.height

                val path = Path().apply {
                    moveTo(0f, height * 0.65f)

                    cubicTo(
                        width * 0.2f, height * 0.45f,
                        width * 0.35f, height * 0.85f,
                        width * 0.55f, height * 0.6f
                    )

                    cubicTo(
                        width * 0.7f, height * 0.4f,
                        width * 0.85f, height * 0.75f,
                        width, height * 0.55f
                    )

                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }

                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color(0xFFE3F2FD),
                            Color(0xFFBBDEFB)
                        )
                    )
                )
            }

            // 🔥 CONTENT
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // ICON
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF64B5F6),
                                    Color(0xFF2196F3)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.BarChart,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "Thống kê",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        "Xem báo cáo và thống kê chi tiết",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        maxLines = 2
                    )
                }

                // NÚT >
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE3F2FD)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF2196F3)
                    )
                }
            }
        }
    }
}