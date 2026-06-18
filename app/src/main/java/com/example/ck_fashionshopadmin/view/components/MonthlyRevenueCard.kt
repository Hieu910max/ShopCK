package com.example.ck_fashionshopadmin.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ck_fashionshopadmin.model.MonthlyRevenue

@Composable
fun MonthlyRevenueCard(

    data: MonthlyRevenue
) {

    Card(
        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(Color.White),

        elevation = CardDefaults.cardElevation(6.dp),

        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(
                "So sánh doanh thu tháng",

                fontWeight = FontWeight.Bold,

                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Column {

                    Text(
                        "Tháng hiện tại",

                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        "%,.0f đ".format(data.currentMonthRevenue),

                        fontWeight = FontWeight.Bold,

                        fontSize = 22.sp,

                        color = Color(0xFF43A047)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF43A047),
                                    Color(0xFF66BB6A)
                                )
                            ),
                            RoundedCornerShape(18.dp)
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        Icons.Default.TrendingUp,

                        contentDescription = null,

                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                "Tháng trước: %,.0f đ"
                    .format(data.previousMonthRevenue),

                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "${"%.1f".format(data.percentChange)}% so với tháng trước",

                color =
                    if (data.percentChange >= 0)
                        Color(0xFF43A047)
                    else
                        Color.Red,

                fontWeight = FontWeight.Bold
            )
        }
    }
}