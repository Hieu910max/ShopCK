package com.example.ck_fashionshopadmin.client.components



import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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

@Composable
fun SanPhamMoiItem(
    item: SanPhamMoi,
    onClick: (SanPhamMoi) -> Unit = {}
) {
    val decimalFormat = DecimalFormat("###,###,###")

    // Xử lý định dạng giá tiền và lỗi Null/Mismatch
    val giaFormatted = try {
        // Ép kiểu giasp về Double, nếu null hoặc lỗi thì để là 0
        val gia = item.giasp?.toDouble() ?: 0.0
        decimalFormat.format(gia) + " Đ"
    } catch (e: Exception) {
        "Liên hệ"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick(item) },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Thay thế Glide bằng AsyncImage (Coil)
            // Dùng ?: "" để sửa lỗi Mismatch String? -> String
            AsyncImage(
                model = item.hinhanh ?: "",
                contentDescription = item.tensanpham ?: "",
                modifier = Modifier
                    .size(120.dp)
                    .padding(4.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tên sản phẩm
            Text(
                text = item.tensanpham ?: "Tên sản phẩm",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                maxLines = 1
            )

            // Giá sản phẩm
            Text(
                text = "Giá: $giaFormatted",
                color = Color.Red,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}