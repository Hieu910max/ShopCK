package com.example.ck_fashionshopadmin.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ck_fashionshopadmin.model.User
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.clickable
@Composable
fun UserItem(
    user: User,
    onToggleStatus: () -> Unit,
    onClick: () -> Unit
){

    val statusColor =
        if (user.status == "active")
            Color(0xFF4CAF50)
        else
            Color.Red

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            Color.White
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            // AVATAR
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFCE4EC)),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = user.name.take(1).uppercase(),
                    color = Color(0xFFD81B60),
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        text = user.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    Box(
                        modifier = Modifier
                            .background(
                                statusColor.copy(alpha = 0.15f),
                                RoundedCornerShape(50)
                            )
                            .padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            )
                    ) {

                        Text(
                            text = user.status.uppercase(),
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = user.email,
                    color = Color.Gray,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .background(
                            if (user.role == "admin")
                                Color(0xFFE3F2FD)
                            else
                                Color(0xFFF5F5F5),
                            RoundedCornerShape(50)
                        )
                        .padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        )
                ) {

                    Text(
                        text = user.role.uppercase(),
                        color =
                            if (user.role == "admin")
                                Color(0xFF1976D2)
                            else
                                Color.Gray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    SmallInfoCard(
                        "${user.totalOrders}",
                        "Đơn"
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    SmallInfoCard(
                        "%,.0fđ".format(user.totalSpent),
                        "Chi tiêu"
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        onClick = onToggleStatus,
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                if (user.status == "active")
                                    Color.Red
                                else
                                    Color(0xFF4CAF50)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {

                        Text(
                            text =
                                if (user.status == "active")
                                    "Block"
                                else
                                    "Mở",
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SmallInfoCard(
    value: String,
    label: String
) {

    Column(
        modifier = Modifier
            .background(
                Color(0xFFF5F5F5),
                RoundedCornerShape(14.dp)
            )
            .padding(
                horizontal = 14.dp,
                vertical = 10.dp
            )
    ) {

        Text(
            text = value,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = label,
            color = Color.Gray,
            fontSize = 12.sp
        )
    }
}