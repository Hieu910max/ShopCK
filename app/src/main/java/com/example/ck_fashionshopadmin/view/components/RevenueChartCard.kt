package com.example.ck_fashionshopadmin.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ck_fashionshopadmin.model.RevenueChartItem
import ir.ehsannarmani.compose_charts.LineChart
import ir.ehsannarmani.compose_charts.models.Line
import androidx.compose.animation.core.tween
import androidx.compose.material3.Icon
@Composable
fun RevenueChartCard(

    chartData: List<RevenueChartItem>
) {

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(Color.White),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {

                Column {

                    Text(
                        "Doanh thu 7 ngày",
                        fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        "Biểu đồ doanh thu tuần này",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF42A5F5),
                                    Color(0xFF1E88E5)
                                )
                            )
                        )
                        .padding(10.dp)
                ) {

                    Icon(
                        Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (chartData.isNotEmpty()) {

                LineChart(

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),

                    data = listOf(

                        Line(

                            label = "Revenue",

                            values = chartData.map {
                                it.revenue.toDouble()
                            },

                            color = Brush.verticalGradient(
                                listOf(
                                    Color(0xFF42A5F5),
                                    Color(0xFF1E88E5)
                                )
                            ),

                            firstGradientFillColor = Color(0xFF90CAF9).copy(alpha = .5f),

                            secondGradientFillColor = Color.Transparent,

                            strokeAnimationSpec = tween(2000),

                            gradientAnimationDelay = 1000
                        )
                    )
                )
            }
        }
    }
}