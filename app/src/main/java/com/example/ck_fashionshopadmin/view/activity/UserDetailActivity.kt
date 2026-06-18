package com.example.ck_fashionshopadmin.view.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ck_fashionshopadmin.model.User
import com.google.firebase.firestore.FirebaseFirestore


class UserDetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val userId = intent.getStringExtra("userId") ?: ""

        setContent {
            var totalOrders by remember {
                mutableStateOf(0)
            }

            var totalSpent by remember {
                mutableStateOf(0.0)
            }
            var user by remember {
                mutableStateOf<User?>(null)
            }

            LaunchedEffect(Unit) {

                FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(userId)
                    .addSnapshotListener { value, error ->

                        if (error != null) {
                            return@addSnapshotListener
                        }

                        val data = value?.toObject(User::class.java)

                        data?.documentId = value?.id ?: ""

                        user = data

                        if (data != null) {

                            FirebaseFirestore.getInstance()
                                .collection("orders")
                                .whereEqualTo("userId", data.id)

                                .get()
                                .addOnSuccessListener { result ->

                                    totalOrders = result.size()

                                    totalSpent =
                                        result.documents.sumOf { doc ->

                                            doc.getDouble("totalAmount")
                                                ?: 0.0
                                        }

                                    println("TOTAL ORDERS = $totalOrders")
                                    println("TOTAL SPENT = $totalSpent")
                                }
                        }
                    }
            }

            user?.let {

                UserDetailScreen(
                    user = it,
                    totalOrders = totalOrders,
                    totalSpent = totalSpent,
                    onBack = {
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun UserDetailScreen(
    user: User,
    totalOrders: Int,
    totalSpent: Double,
    onBack: () -> Unit
){

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F8F8))
            .verticalScroll(rememberScrollState())
    ) {

        // HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onBack) {

                Icon(Icons.Default.ArrowBack, null)
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Chi tiết người dùng",
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp)
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFCE4EC)),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = user.name.take(1).uppercase(),
                        color = Color(0xFFD81B60),
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = user.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = user.email,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(20.dp))

                Divider()

                UserInfoRow("Số điện thoại", user.phone)

                UserInfoRow("Địa chỉ", user.address)

                UserInfoRow("Vai trò", user.role)

                UserInfoRow("Trạng thái", user.status)

                UserInfoRow(
                    "Tổng đơn",
                    totalOrders.toString()
                )

                UserInfoRow(
                    "Chi tiêu",
                    "%,.0f đ".format(totalSpent)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun UserInfoRow(
    title: String,
    value: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            text = title,
            color = Color.Gray
        )

        Text(
            text = value,
            fontWeight = FontWeight.SemiBold
        )
    }
}