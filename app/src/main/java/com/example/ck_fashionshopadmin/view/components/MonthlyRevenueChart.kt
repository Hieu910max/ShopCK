
package com.example.ck_fashionshopadmin.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ck_fashionshopadmin.model.MonthlyChartItem
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.clickable


@Composable
fun MonthlyRevenueChart(
    data: List<MonthlyChartItem>
) {

    val maxRevenue =
        data.maxOfOrNull { it.revenue } ?: 1f
    var selectedIndex by remember {
        mutableStateOf(-1)
    }
    val totalRevenue =
        data.sumOf { it.revenue.toDouble() }

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(28.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        elevation = CardDefaults.cardElevation(6.dp)
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Text(
                text = "Doanh thu theo tháng",

                fontSize = 20.sp,

                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Tổng năm: %,.0f đ"
                    .format(totalRevenue),

                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.height(220.dp),

                    verticalArrangement =
                        Arrangement.SpaceBetween
                ) {


                    Text(
                        "${(maxRevenue / 1000000).toInt()}tr",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    Text(
                        "${(maxRevenue * 0.75f / 1000000).toInt()}tr",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    Text(
                        "${(maxRevenue * 0.5f / 1000000).toInt()}tr",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    Text(
                        "${(maxRevenue * 0.25f / 1000000).toInt()}tr",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    Text(
                        "0tr",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment = Alignment.Bottom
                ) {

                    data.forEachIndexed { index, item ->

                        val ratio =
                            item.revenue / maxRevenue

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {
                            if (selectedIndex == index) {

                                Text(
                                    text = "%,.0f đ"
                                        .format(item.revenue),

                                    fontSize = 10.sp,

                                    fontWeight = FontWeight.Bold,

                                    color = Color(0xFF7E57C2)
                                )

                                Spacer(modifier = Modifier.height(4.dp))
                            }

                            Box(
                                modifier = Modifier

                                    .clickable {
                                        selectedIndex = index
                                    }
                                    .width(18.dp)

                                    .height(
                                        (160 * ratio).dp
                                    )

                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp
                                        )
                                    )

                                    .background(
                                        if (ratio > 0.8f) {

                                            Brush.verticalGradient(
                                                listOf(
                                                    Color(0xFF7E57C2),
                                                    Color(0xFFB39DDB)
                                                )
                                            )

                                        } else {

                                            Brush.verticalGradient(
                                                listOf(
                                                    Color(0xFF42A5F5),
                                                    Color(0xFF90CAF9)
                                                )
                                            )
                                        }
                                    )
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = item.month,

                                fontSize = 11.sp,

                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}
