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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ck_fashionshopadmin.model.RevenueChartItem
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
@Composable
fun WeeklyRevenueChartCard(

    chartData: List<RevenueChartItem>
) {

    val maxRevenue =
        (chartData.maxOfOrNull { it.revenue } ?: 0f)
            .coerceAtLeast(1f)
    var selectedIndex by remember {
        mutableStateOf(-1)
    }
    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            Color.White
        ),

        elevation = CardDefaults.cardElevation(5.dp)
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(
                text = "Doanh thu 7 ngày",

                fontWeight = FontWeight.Bold,

                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Biểu đồ doanh thu tuần này",

                color = Color.Gray,

                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .pointerInput(chartData) {

                        detectTapGestures { offset ->

                            if (chartData.isEmpty())
                                return@detectTapGestures

                            val widthPerItem =
                                size.width / chartData.size

                            selectedIndex =
                                (offset.x / widthPerItem)
                                    .toInt()
                                    .coerceIn(
                                        0,
                                        chartData.lastIndex
                                    )
                        }
                    }
            ) {

                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {

                    val width = size.width

                    val height = size.height

                    val leftPadding = 90f

                    val chartWidth =
                        width - leftPadding

                    val spacing =
                        if (chartData.size > 1)
                            chartWidth / (chartData.size - 1)
                        else
                            chartWidth

                    val points =
                        chartData.mapIndexed { index, item ->

                            val x =
                                leftPadding + spacing * index

                            val topPadding = 40f

                            val y =
                                height -
                                        ((item.revenue / maxRevenue)
                                                * (height - topPadding))

                            Offset(x, y)
                        }

                    if (points.isEmpty())
                        return@Canvas

                    // GRID

                    for (i in 0..4) {

                        val y = height / 4 * i

                        drawLine(
                            color = Color(0xFFEAEAEA),

                            start = Offset(leftPadding, y),

                            end = Offset(width, y),

                            strokeWidth = 2f
                        )
                    }

                    // TEXT TIỀN

                    val steps = 4

                    for (i in 0..steps) {

                        val value =
                            maxRevenue -
                                    (maxRevenue / steps * i)

                        val y =
                            (i.toFloat() / steps) * height

                        drawContext.canvas.nativeCanvas.drawText(

                            "${(value / 1000000).toInt()}tr",

                            10f,

                            y,

                            android.graphics.Paint().apply {

                                color =
                                    android.graphics.Color.GRAY

                                textSize = 28f
                            }
                        )
                    }

                    // FILL PATH

                    val fillPath = Path().apply {

                        moveTo(points.first().x, height)

                        points.forEach {

                            lineTo(it.x, it.y)
                        }

                        lineTo(points.last().x, height)

                        close()
                    }

                    drawPath(
                        path = fillPath,

                        brush = Brush.verticalGradient(
                            listOf(
                                Color(0x664A5CFF),
                                Color.Transparent
                            )
                        )
                    )

                    // LINE PATH

                    val linePath = Path().apply {

                        points.forEachIndexed { index, point ->

                            if (index == 0) {

                                moveTo(point.x, point.y)

                            } else {

                                lineTo(point.x, point.y)
                            }
                        }
                    }

                    drawPath(
                        path = linePath,

                        color = Color(0xFF5B5FEF),

                        style = Stroke(
                            width = 6f,

                            cap = StrokeCap.Round
                        )
                    )

                    // POINTS

                    points.forEachIndexed { index, point ->

                        drawCircle(
                            color = Color.White,

                            radius = 11f,

                            center = point
                        )

                        drawCircle(
                            color = Color(0xFF5B5FEF),

                            radius = 7f,

                            center = point
                        )

                        if (selectedIndex == index) {

                            drawContext.canvas.nativeCanvas.drawText(

                                "${chartData[index].label}: ${
                                    "%,.0f".format(
                                        chartData[index].revenue
                                    )
                                }đ",

                                point.x - 120f,

                                point.y - 30f,

                                android.graphics.Paint().apply {

                                    color =
                                        android.graphics.Color.BLACK

                                    textSize = 34f

                                    isFakeBoldText = true
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                chartData.forEach {

                    Text(
                        text = it.label,

                        fontWeight = FontWeight.Medium,

                        color = Color.Gray
                    )
                }
            }
        }
    }
}