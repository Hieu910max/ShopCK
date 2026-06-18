package com.example.ck_fashionshopadmin.controller

import com.example.ck_fashionshopadmin.model.DashboardStats
import com.google.firebase.firestore.FirebaseFirestore
import com.example.ck_fashionshopadmin.model.RevenueChartItem
import com.example.ck_fashionshopadmin.model.TopProduct
import com.example.ck_fashionshopadmin.model.TopCustomer
import java.util.Calendar
import com.example.ck_fashionshopadmin.model.MonthlyRevenue
import com.example.ck_fashionshopadmin.model.MonthlyChartItem
import java.text.SimpleDateFormat
import java.util.Locale
import com.example.ck_fashionshopadmin.model.WeeklyRevenueSummary
import com.example.ck_fashionshopadmin.model.LowStockProduct
class StatisticsController {

    private val db = FirebaseFirestore.getInstance()

    fun loadDashboardStats(
        onResult: (DashboardStats) -> Unit
    ) {

        db.collection("products")
            .get()
            .addOnSuccessListener { products ->

                db.collection("orders")
                    .get()
                    .addOnSuccessListener { orders ->

                        db.collection("users")
                            .get()
                            .addOnSuccessListener { users ->

                                var revenue = 0.0

                                orders.documents.forEach {

                                    revenue +=
                                        it.getDouble("totalAmount") ?: 0.0
                                }

                                val stats = DashboardStats(

                                    totalProducts = products.size(),

                                    totalOrders = orders.size(),

                                    totalUsers = users.size(),

                                    totalRevenue = revenue
                                )

                                onResult(stats)
                            }
                    }
            }
    }



    fun loadWeeklyRevenueChart(

        onResult: (List<RevenueChartItem>) -> Unit
    ) {

        val calendar = Calendar.getInstance()

        val today =
            calendar.timeInMillis

        val sevenDaysAgo =
            today - (7 * 24 * 60 * 60 * 1000L)

        val revenueMap =
            linkedMapOf<String, Float>()

        // tạo sẵn 7 ngày gần nhất
        for (i in 6 downTo 0) {

            val cal = Calendar.getInstance()

            cal.timeInMillis =
                today - (i * 24 * 60 * 60 * 1000L)

            val format =
                SimpleDateFormat("dd/MM", Locale.getDefault())

            val label =
                format.format(cal.time)

            revenueMap[label] = 0f
        }

        db.collection("orders")
            .get()
            .addOnSuccessListener { result ->

                result.documents.forEach { doc ->

                    val status =
                        doc.getString("status") ?: ""

                    val createdAt =
                        doc.getLong("createdAt") ?: 0L

                    // chỉ lấy 7 ngày gần nhất
                    if (
                        status == "DELIVERED" &&
                        createdAt >= sevenDaysAgo
                    ) {

                        val total =
                            (doc.getDouble("totalAmount")
                                ?: 0.0).toFloat()

                        calendar.timeInMillis =
                            createdAt

                        val format =
                            SimpleDateFormat("dd/MM", Locale.getDefault())

                        val label =
                            format.format(calendar.time)

                        revenueMap[label] =
                            revenueMap[label]!! + total
                    }
                }

                val chartData =
                    revenueMap.map {

                        RevenueChartItem(

                            label = it.key,

                            revenue = it.value
                        )
                    }

                onResult(chartData)
            }
    }



    fun loadTopProducts(

        onResult: (List<TopProduct>) -> Unit
    ) {

        db.collection("orders")
            .get()
            .addOnSuccessListener { result ->

                val productMap =
                    mutableMapOf<String, TopProduct>()

                result.documents.forEach { order ->

                    val items =
                        order.get("items") as? List<HashMap<String, Any>>
                            ?: emptyList()

                    items.forEach { item ->

                        val name =
                            item["productName"] as? String ?: ""

                        val image =
                            item["productImage"] as? String ?: ""

                        val quantity =
                            (item["quantity"] as? Long ?: 0L).toInt()

                        val price =
                            (item["productPrice"] as? Number ?: 0).toDouble()

                        val old =
                            productMap[name]

                        if (old == null) {

                            productMap[name] = TopProduct(

                                name = name,

                                image = image,

                                sold = quantity,

                                revenue = quantity * price
                            )

                        } else {

                            productMap[name] = old.copy(

                                sold = old.sold + quantity,

                                revenue =
                                    old.revenue + (quantity * price)
                            )
                        }
                    }
                }

                val topProducts =
                    productMap.values
                        .sortedByDescending { it.sold }
                        .take(5)

                onResult(topProducts)
            }
    }
    fun loadOrderStatusStats(

        onResult: (Map<String, Int>) -> Unit
    ) {

        db.collection("orders")
            .get()
            .addOnSuccessListener { result ->

                val statusMap = mutableMapOf(

                    "PENDING" to 0,
                    "CONFIRMED" to 0,
                    "SHIPPING" to 0,
                    "DELIVERED" to 0,
                    "CANCELLED" to 0
                )

                result.documents.forEach { doc ->

                    val status =
                        doc.getString("status") ?: "PENDING"

                    statusMap[status] =
                        (statusMap[status] ?: 0) + 1
                }

                onResult(statusMap)
            }
    }
    fun loadTopCustomers(

        onResult: (List<TopCustomer>) -> Unit
    ) {

        db.collection("orders")
            .get()
            .addOnSuccessListener { ordersResult ->

                val customerMap =
                    mutableMapOf<String, TopCustomer>()

                ordersResult.documents.forEach { order ->

                    val email =
                        order.getString("userEmail") ?: ""

                    val name =
                        order.getString("userName") ?: "Khách hàng"

                    val avatar =
                        order.getString("userAvatar") ?: ""

                    val total =
                        order.getDouble("totalAmount") ?: 0.0

                    val old =
                        customerMap[email]

                    if (old == null) {

                        customerMap[email] = TopCustomer(

                            name = name,

                            email = email,

                            avatar = avatar,

                            totalSpent = total,

                            totalOrders = 1
                        )

                    } else {

                        customerMap[email] = old.copy(

                            totalSpent =
                                old.totalSpent + total,

                            totalOrders =
                                old.totalOrders + 1
                        )
                    }
                }

                val topCustomers =
                    customerMap.values
                        .sortedByDescending {
                            it.totalSpent
                        }
                        .take(5)

                onResult(topCustomers)
            }
    }
    fun loadMonthlyRevenue(

        onResult: (MonthlyRevenue) -> Unit
    ) {

        val calendar = Calendar.getInstance()

        val currentMonth =
            calendar.get(Calendar.MONTH) + 1

        val currentYear =
            calendar.get(Calendar.YEAR)

        val previousMonth =
            if (currentMonth == 1) 12 else currentMonth - 1

        val previousYear =
            if (currentMonth == 1)
                currentYear - 1
            else
                currentYear

        db.collection("orders")
            .get()
            .addOnSuccessListener { result ->

                var currentRevenue = 0.0

                var previousRevenue = 0.0

                result.documents.forEach { doc ->

                    val month =
                        doc.getLong("month")?.toInt() ?: 0

                    val year =
                        doc.getLong("year")?.toInt() ?: 0

                    val total =
                        doc.getDouble("totalAmount") ?: 0.0

                    val status =
                        doc.getString("status") ?: ""

                    // chỉ tính đơn đã giao
                    if (status == "DELIVERED") {

                        if (
                            month == currentMonth &&
                            year == currentYear
                        ) {
                            currentRevenue += total
                        }

                        if (
                            month == previousMonth &&
                            year == previousYear
                        ) {
                            previousRevenue += total
                        }
                    }
                }

                val percent = if (previousRevenue > 0) {

                    (
                            (currentRevenue - previousRevenue)
                                    / previousRevenue
                            ) * 100

                } else 100.0

                onResult(
                    MonthlyRevenue(
                        currentMonthRevenue = currentRevenue,
                        previousMonthRevenue = previousRevenue,
                        percentChange = percent
                    )
                )
            }
    }
    fun loadMonthlyChart(

        onResult: (List<MonthlyChartItem>) -> Unit
    ) {

        val revenueMap = linkedMapOf(

            "T1" to 0f,
            "T2" to 0f,
            "T3" to 0f,
            "T4" to 0f,
            "T5" to 0f,
            "T6" to 0f,
            "T7" to 0f,
            "T8" to 0f,
            "T9" to 0f,
            "T10" to 0f,
            "T11" to 0f,
            "T12" to 0f
        )

        db.collection("orders")
            .get()
            .addOnSuccessListener { result ->

                result.documents.forEach { doc ->

                    val month =
                        doc.getLong("month")?.toInt() ?: 0

                    val revenue =
                        (doc.getDouble("totalAmount")
                            ?: 0.0).toFloat()

                    val status =
                        doc.getString("status") ?: ""

                    if (status == "DELIVERED") {

                        val key = "T$month"

                        if (revenueMap.containsKey(key)) {

                            revenueMap[key] =
                                revenueMap[key]!! + revenue
                        }
                    }
                }

                val chartData =
                    revenueMap.map {

                        MonthlyChartItem(
                            month = it.key,
                            revenue = it.value
                        )
                    }

                onResult(chartData)
            }
    }
    fun loadWeeklyRevenueSummary(

        onResult: (WeeklyRevenueSummary) -> Unit
    ) {

        val calendar = Calendar.getInstance()

        val today = calendar.timeInMillis

        val sevenDaysAgo =
            today - (7 * 24 * 60 * 60 * 1000L)

        val fourteenDaysAgo =
            today - (14 * 24 * 60 * 60 * 1000L)

        db.collection("orders")
            .get()
            .addOnSuccessListener { result ->

                var currentWeekRevenue = 0.0

                var lastWeekRevenue = 0.0

                result.documents.forEach { doc ->

                    val createdAt =
                        doc.getLong("createdAt") ?: 0L

                    val total =
                        doc.getDouble("totalAmount") ?: 0.0

                    val status =
                        doc.getString("status") ?: ""

                    if (status == "DELIVERED") {

                        if (createdAt >= sevenDaysAgo) {

                            currentWeekRevenue += total
                        }

                        else if (
                            createdAt in
                            fourteenDaysAgo until sevenDaysAgo
                        ) {

                            lastWeekRevenue += total
                        }
                    }
                }

                val percentChange =
                    if (lastWeekRevenue > 0) {

                        (
                                (currentWeekRevenue -
                                        lastWeekRevenue)
                                        / lastWeekRevenue
                                ) * 100

                    } else 100.0

                val format =
                    SimpleDateFormat(
                        "dd/MM",
                        Locale.getDefault()
                    )

                val startDate =
                    format.format(fourteenDaysAgo)

                val endDate =
                    format.format(sevenDaysAgo)

                onResult(
                    WeeklyRevenueSummary(

                        totalRevenue =
                            currentWeekRevenue,

                        percentChange =
                            percentChange,

                        lastWeekLabel =
                            "$startDate - $endDate"
                    )
                )
            }
    }
    fun loadLowStockProducts(

        onResult: (List<LowStockProduct>) -> Unit
    ) {

        db.collection("products")
            .get()
            .addOnSuccessListener { result ->

                val lowStockProducts =
                    mutableListOf<LowStockProduct>()

                result.documents.forEach { doc ->

                    val stock =
                        (doc.getLong("quantity")
                            ?: 0L).toInt()

                    val images =
                        doc.get("images") as? List<String>
                            ?: emptyList()

                    val image =
                        images.firstOrNull() ?: ""

                    // stock dưới 5
                    if (stock in 1..4) {

                        lowStockProducts.add(

                            LowStockProduct(

                                name =
                                    doc.getString("name") ?: "",

                                image = image,

                                stock = stock
                            )
                        )
                    }
                }

                onResult(lowStockProducts)
            }
    }
}