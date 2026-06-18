package com.example.ck_fashionshopadmin.view.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.ck_fashionshopadmin.controller.StatisticsController
import com.example.ck_fashionshopadmin.model.RevenueChartItem
import com.example.ck_fashionshopadmin.view.components.RevenueChartCard
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.People
import androidx.compose.ui.graphics.Brush
import com.example.ck_fashionshopadmin.view.components.KpiCard
import com.example.ck_fashionshopadmin.model.TopProduct
import com.example.ck_fashionshopadmin.view.components.TopProductCard
import androidx.compose.foundation.lazy.itemsIndexed
import com.example.ck_fashionshopadmin.model.StatisticFilter
import com.example.ck_fashionshopadmin.view.components.OrderStatusCard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Inventory
import com.example.ck_fashionshopadmin.view.components.OrderPieChartCard
import com.example.ck_fashionshopadmin.model.TopCustomer
import com.example.ck_fashionshopadmin.view.components.TopCustomerCard
import com.example.ck_fashionshopadmin.model.MonthlyRevenue
import com.example.ck_fashionshopadmin.view.components.MonthlyRevenueCard
import com.example.ck_fashionshopadmin.model.MonthlyChartItem
import com.example.ck_fashionshopadmin.view.components.MonthlyRevenueChart
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.activity.compose.LocalActivity
import com.example.ck_fashionshopadmin.model.WeeklyRevenueSummary
import com.example.ck_fashionshopadmin.view.components.WeeklyRevenueSummaryCard
import androidx.compose.material.icons.filled.Storefront
import com.example.ck_fashionshopadmin.view.components.WeeklyRevenueChartCard
import com.example.ck_fashionshopadmin.model.LowStockProduct
import com.example.ck_fashionshopadmin.view.components.LowStockProductCard
class StatisticsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            StatisticsScreen()
        }
    }
}

@Composable
fun StatisticsScreen() {
    var totalRevenue by remember {
        mutableStateOf(0.0)
    }
    var monthlyRevenue by remember {

        mutableStateOf(MonthlyRevenue())
    }

    var totalOrders by remember {
        mutableStateOf(0)
    }

    var totalUsers by remember {
        mutableStateOf(0)
    }

    var totalProducts by remember {
        mutableStateOf(0)
    }


    val controller = StatisticsController()

    var chartData by remember {
        mutableStateOf<List<RevenueChartItem>>(emptyList())
    }
    var monthlyChartData by remember {
        mutableStateOf<List<MonthlyChartItem>>(emptyList())
    }
    var topCustomers by remember {

        mutableStateOf<List<TopCustomer>>(emptyList())
    }
    var topProducts by remember {
        mutableStateOf<List<TopProduct>>(emptyList())
    }
    var lowStockProducts by remember {

        mutableStateOf<List<LowStockProduct>>(emptyList())
    }
    var selectedFilter by remember {

        mutableStateOf(StatisticFilter.WEEK)
    }
    var weeklySummary by remember {

        mutableStateOf(
            WeeklyRevenueSummary()
        )
    }
    var selectedTab by remember {
        mutableStateOf(0)
    }

    val tabs = listOf(
        "Tổng quan",
        "Sản phẩm",
        "Khách hàng",
        "Đơn hàng"
    )
    var orderStatusStats by remember {

        mutableStateOf<Map<String, Int>>(emptyMap())
    }

    LaunchedEffect(Unit) {

        controller.loadWeeklyRevenueChart {

            chartData = it
        }
        controller.loadMonthlyChart {

            monthlyChartData = it
        }
        controller.loadDashboardStats {

            totalRevenue = it.totalRevenue

            totalOrders = it.totalOrders

            totalUsers = it.totalUsers
            totalProducts = it.totalProducts
        }
        controller.loadTopProducts {

            topProducts = it
        }
        controller.loadLowStockProducts {

            lowStockProducts = it
        }
        controller.loadOrderStatusStats {

            orderStatusStats = it
        }
        controller.loadTopCustomers {

            topCustomers = it
        }
        controller.loadMonthlyRevenue {

            monthlyRevenue = it
        }
        controller.loadWeeklyRevenueSummary {

            weeklySummary = it
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F8F8))
    ) {

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    val activity = LocalActivity.current

                    IconButton(
                        onClick = {
                            activity?.finish()
                        }
                    ) {

                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = null
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        "Thống kê doanh thu",

                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )

                }
            }
            item {

                Column {

                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.White
                    ) {

                        tabs.forEachIndexed { index, title ->

                            Tab(
                                selected = selectedTab == index,

                                onClick = {
                                    selectedTab = index
                                },

                                text = {
                                    Text(
                                        title,
                                        fontWeight =
                                            if (selectedTab == index)
                                                FontWeight.Bold
                                            else
                                                FontWeight.Normal
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            if (selectedTab == 0) {
                item {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Row(
                            horizontalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            Box(
                                modifier = Modifier.weight(1f)
                            ) {

                                KpiCard(

                                    title = "Doanh thu",

                                    value = "%,.0f đ"
                                        .format(totalRevenue),

                                    icon = Icons.Default.AttachMoney,

                                    gradient = Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF43A047),
                                            Color(0xFF66BB6A)
                                        )
                                    )
                                )
                            }

                            Box(
                                modifier = Modifier.weight(1f)
                            ) {

                                KpiCard(

                                    title = "Đơn hàng",

                                    value = totalOrders.toString(),

                                    icon = Icons.Default.PendingActions,

                                    gradient = Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF1E88E5),
                                            Color(0xFF42A5F5)
                                        )
                                    )
                                )
                            }
                        }

                        Row(
                            horizontalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            Box(
                                modifier = Modifier.weight(1f)
                            ) {

                                KpiCard(

                                    title = "Người dùng",

                                    value = totalUsers.toString(),

                                    icon = Icons.Default.People,

                                    gradient = Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF8E24AA),
                                            Color(0xFFBA68C8)
                                        )
                                    )
                                )
                            }

                            Box(
                                modifier = Modifier.weight(1f)
                            ) {

                                KpiCard(

                                    title = "Sản phẩm",

                                    value = totalProducts.toString(),

                                    icon = Icons.Default.Storefront,

                                    gradient = Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFFFF9800),
                                            Color(0xFFFFB74D)
                                        )
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                item {

                    WeeklyRevenueSummaryCard(
                        weeklySummary
                    )
                }
            }
            if (selectedTab == 0) {

                item {

                    WeeklyRevenueChartCard(chartData)
                }
            }
            if (selectedTab == 0) {

                item {

                    MonthlyRevenueCard(monthlyRevenue)
                }
            }
            if (selectedTab == 0) {

                item {

                    MonthlyRevenueChart(monthlyChartData)
                }
            }
            if (selectedTab == 3) {
                item {

                    OrderPieChartCard(
                        stats = orderStatusStats
                    )
                }
            }
            if (selectedTab == 3) {
                item {

                    Text(
                        "Trạng thái đơn hàng",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }
            if (selectedTab == 3) {
                item {

                    val total =
                        orderStatusStats.values.sum().toFloat()
                            .coerceAtLeast(1f)

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        OrderStatusCard(
                            title = "Chờ xác nhận",

                            count = orderStatusStats["PENDING"] ?: 0,

                            progress =
                                (orderStatusStats["PENDING"] ?: 0) / total,

                            color = Color(0xFFFF9800),

                            icon = Icons.Default.Pending
                        )

                        OrderStatusCard(
                            title = "Đã xác nhận",

                            count = orderStatusStats["CONFIRMED"] ?: 0,

                            progress =
                                (orderStatusStats["CONFIRMED"] ?: 0) / total,

                            color = Color(0xFF42A5F5),

                            icon = Icons.Default.Inventory
                        )

                        OrderStatusCard(
                            title = "Đang giao",

                            count = orderStatusStats["SHIPPING"] ?: 0,

                            progress =
                                (orderStatusStats["SHIPPING"] ?: 0) / total,

                            color = Color(0xFF7E57C2),

                            icon = Icons.Default.LocalShipping
                        )

                        OrderStatusCard(
                            title = "Hoàn thành",

                            count = orderStatusStats["DELIVERED"] ?: 0,

                            progress =
                                (orderStatusStats["DELIVERED"] ?: 0) / total,

                            color = Color(0xFF43A047),

                            icon = Icons.Default.CheckCircle
                        )

                        OrderStatusCard(
                            title = "Đã huỷ",

                            count = orderStatusStats["CANCELLED"] ?: 0,

                            progress =
                                (orderStatusStats["CANCELLED"] ?: 0) / total,

                            color = Color(0xFFE53935),

                            icon = Icons.Default.Cancel
                        )
                    }
                }
            }

            if (selectedTab == 1) {
                item {

                    Text(
                        text = "⚠ Sản phẩm sắp hết hàng",

                        fontWeight = FontWeight.Bold,

                        fontSize = 20.sp
                    )
                }
                itemsIndexed(lowStockProducts) { _, product ->

                    LowStockProductCard(product)
                }
            }
            if (selectedTab == 1) {
                item {

                    Text(
                        text = "Top sản phẩm bán chạy",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
                itemsIndexed(topProducts) { index, product ->

                    TopProductCard(

                        product = product,

                        rank = index + 1
                    )
                }
            }


            if (selectedTab == 2) {
                item {

                    Text(
                        "Khách hàng VIP",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }

                itemsIndexed(topCustomers) { index, customer ->

                    TopCustomerCard(

                        customer = customer,

                        rank = index + 1
                    )
                }
            }
        }
    }
}