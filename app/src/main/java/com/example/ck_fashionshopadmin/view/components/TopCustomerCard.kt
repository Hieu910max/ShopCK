package com.example.ck_fashionshopadmin.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ck_fashionshopadmin.model.TopCustomer

@Composable
fun TopCustomerCard(

    customer: TopCustomer,

    rank: Int
) {

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(22.dp),

        colors = CardDefaults.cardColors(Color.White),

        elevation = CardDefaults.cardElevation(5.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Box {

                if (customer.avatar.isNotEmpty()) {

                    AsyncImage(
                        model = customer.avatar,

                        contentDescription = null,

                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape),

                        contentScale = ContentScale.Crop
                    )

                } else {

                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF42A5F5),
                                        Color(0xFF7E57C2)
                                    )
                                )
                            ),

                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            customer.name.take(1),

                            color = Color.White,

                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (rank == 1) {

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFC107)),

                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            Icons.Default.Star,

                            contentDescription = null,

                            tint = Color.White,

                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    customer.name,

                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    customer.email,

                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    "Đơn hàng: ${customer.totalOrders}",

                    color = Color(0xFF1E88E5)
                )
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {

                Text(
                    "%,.0f đ".format(customer.totalSpent),

                    fontWeight = FontWeight.Bold,

                    color = Color(0xFF43A047)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    "VIP",

                    color = Color(0xFFFF9800),

                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}