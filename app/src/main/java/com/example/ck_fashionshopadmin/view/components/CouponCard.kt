package com.example.ck_fashionshopadmin.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ck_fashionshopadmin.model.Coupon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
@Composable
fun CouponCard(

    coupon: Coupon,

    onToggle: (Boolean) -> Unit,

    onDelete: () -> Unit
){

    val formatter =
        SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        )

    val date =
        formatter.format(
            Date(coupon.expiredAt)
        )
    val isExpired =

        System.currentTimeMillis() >
                coupon.expiredAt
    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        elevation = CardDefaults.cardElevation(4.dp)
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column {

                    Text(
                        text = coupon.title,

                        fontWeight = FontWeight.Bold,

                        fontSize = 22.sp
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text =
                            "Giảm ${coupon.discountPercent}%",

                        color = Color(0xFF7E57C2),

                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = "HSD: $date",

                        color = Color.Gray
                    )
                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(

                        text =
                            if (isExpired)
                                "Đã hết hạn"
                            else
                                "Đang hoạt động",

                        color =
                            if (isExpired)
                                Color.Red
                            else
                                Color(0xFF43A047),

                        fontWeight = FontWeight.SemiBold,

                        fontSize = 12.sp
                    )
                }
                Column(
                    horizontalAlignment =
                        Alignment.End
                ) {

                    IconButton(
                        onClick = {

                            onDelete()
                        }
                    ) {

                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null,
                            tint = Color.Red
                        )
                    }

                    Switch(

                        checked = coupon.active,

                        enabled = !isExpired,

                        onCheckedChange = {

                            onToggle(it)
                        }
                    )
                }
            }
        }
    }
}