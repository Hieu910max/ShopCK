package com.example.ck_fashionshopadmin.client.components
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ck_fashionshopadmin.model.SanPhamMoi
import java.text.DecimalFormat
@Composable
fun AoPhongItem(
    item: SanPhamMoi,
    onClick: (SanPhamMoi) -> Unit = {}
) {
    val giaFormatted = try {
        java.text.DecimalFormat("###,###,###").format(item.giasp) + "đ"
    } catch (e: Exception) {
        "${item.giasp}đ"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .background(
                color = Color(0xFFFFF1F5), // 💖 nền hồng pastel
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick(item) }
            .padding(10.dp)
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {

            // 🔥 ẢNH SẢN PHẨM
            AsyncImage(
                model = item.hinhanh,
                contentDescription = item.tensanpham,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {

                // 🔥 TÊN
                Text(
                    text = item.tensanpham,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF333333),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 🔥 GIÁ (HỒNG NHƯNG SANG)
                Text(
                    text = giaFormatted,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD81B60)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 🔥 MÔ TẢ
                Text(
                    text = item.mota,
                    fontSize = 12.sp,
                    color = Color(0xFF777777),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 🔥 ICON TIM (CUTE)
            Text(
                text = "♥",
                color = Color(0xFFD81B60),
                fontSize = 18.sp,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

@Composable
fun LoadingItem() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Color(0xFFFF5722))
    }
}