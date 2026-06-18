package com.example.ck_fashionshopadmin.view.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OrderPieChartCard(

    stats: Map<String, Int>
) {

    val total =
        stats.values.sum().toFloat()
            .coerceAtLeast(1f)

    val chartData = listOf(

        Triple(
            "Pending",
            stats["PENDING"] ?: 0,
            Color(0xFFFF9800)
        ),

        Triple(
            "Confirmed",
            stats["CONFIRMED"] ?: 0,
            Color(0xFF42A5F5)
        ),

        Triple(
            "Shipping",
            stats["SHIPPING"] ?: 0,
            Color(0xFF7E57C2)
        ),

        Triple(
            "Delivered",
            stats["DELIVERED"] ?: 0,
            Color(0xFF43A047)
        ),

        Triple(
            "Cancelled",
            stats["CANCELLED"] ?: 0,
            Color(0xFFE53935)
        )
    )

    Card(
        shape = RoundedCornerShape(22.dp),

        colors = CardDefaults.cardColors(Color.White),

        elevation = CardDefaults.cardElevation(5.dp),

        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                "Phân bố đơn hàng",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {

                Canvas(
                    modifier = Modifier.size(220.dp)
                ) {

                    var startAngle = -90f

                    chartData.forEach { item ->

                        val sweep =
                            (item.second / total) * 360f

                        drawArc(
                            color = item.third,

                            startAngle = startAngle,

                            sweepAngle = sweep,

                            useCenter = false,

                            style = Stroke(
                                width = 55f
                            ),

                            size = Size(size.width, size.height)
                        )

                        startAngle += sweep
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        total.toInt().toString(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp
                    )

                    Text(
                        "Đơn hàng",
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                chartData.forEach { item ->

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(
                                    item.third,
                                    RoundedCornerShape(50)
                                )
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            item.first,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            "${item.second}"
                        )
                    }
                }
            }
        }
    }
}