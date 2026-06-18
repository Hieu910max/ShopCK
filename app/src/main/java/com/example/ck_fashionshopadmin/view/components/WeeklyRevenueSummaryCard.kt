package com.example.ck_fashionshopadmin.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ck_fashionshopadmin.model.WeeklyRevenueSummary

@Composable
fun WeeklyRevenueSummaryCard(

    data: WeeklyRevenueSummary
) {

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            Color.White
        ),

        elevation = CardDefaults.cardElevation(5.dp)
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Text(
                text = "Doanh thu",

                fontWeight = FontWeight.Bold,

                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text =
                    "%,.0f đ".format(data.totalRevenue),

                fontWeight = FontWeight.Bold,

                fontSize = 34.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Tổng doanh thu trong tuần",

                color = Color.Gray,

                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Row(
                    modifier = Modifier
                        .background(
                            Color(0xFFE8F5E9),
                            RoundedCornerShape(30.dp)
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = 5.dp
                        ),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(
                        Icons.Default.KeyboardArrowUp,

                        contentDescription = null,

                        tint = Color(0xFF43A047)
                    )

                    Spacer(
                        modifier = Modifier.width(2.dp)
                    )

                    Text(
                        text =
                            "${"%.1f".format(data.percentChange)}%",

                        color = Color(0xFF43A047),

                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text =
                        "so với ${data.lastWeekLabel}",

                    color = Color.Gray
                )
            }
        }
    }
}