package com.example.ck_fashionshopadmin.client.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ck_fashionshopadmin.model.SanPhamMoi
import java.text.DecimalFormat

class ChiTietActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Nhận dữ liệu sản phẩm từ Intent
        val sanPham = intent.getSerializableExtra("chitiet") as? SanPhamMoi

        setContent {
            if (sanPham != null) {
                ChiTietScreen(sanPham = sanPham, onBack = { finish() })
            } else {
                // Xử lý nếu không có dữ liệu (Lỗi)
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Không tìm thấy thông tin sản phẩm")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChiTietScreen(sanPham: SanPhamMoi, onBack: () -> Unit) {
    val decimalFormat = DecimalFormat("###,###,###")
    val giaFormatted = try {
        decimalFormat.format(sanPham.giasp?.toDouble() ?: 0.0) + " Đ"
    } catch (e: Exception) {
        "Liên hệ"
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Chi tiết sản phẩm", fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            // Nút Thêm vào giỏ hàng ở dưới cùng
            Surface(shadowElevation = 8.dp) {
                Button(
                    onClick = { /* Xử lý thêm vào giỏ hàng */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5722)),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("THÊM VÀO GIỎ HÀNG", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()) // Cho phép cuộn trang
                .background(Color.White)
        ) {
            // 1. Ảnh sản phẩm lớn
            AsyncImage(
                model = sanPham.hinhanh ?: "",
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                contentScale = ContentScale.Fit
            )

            Column(modifier = Modifier.padding(16.dp)) {
                // 2. Tên sản phẩm
                Text(
                    text = sanPham.tensanpham ?: "Tên sản phẩm",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 3. Giá sản phẩm
                Text(
                    text = giaFormatted,
                    color = Color.Red,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Divider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFEEEEEE))

                // 4. Tiêu đề mô tả
                Text(
                    text = "Mô tả sản phẩm",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 5. Nội dung mô tả
                Text(
                    text = sanPham.mota ?: "Chưa có mô tả cho sản phẩm này.",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp,
                    color = Color.DarkGray
                )

                // Khoảng trống dưới cùng để không bị nút đè lên nội dung
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}