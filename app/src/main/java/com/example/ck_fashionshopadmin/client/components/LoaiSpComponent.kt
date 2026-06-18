package com.example.ck_fashionshopadmin.client.components


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ck_fashionshopadmin.model.LoaiSp

@Composable
fun LoaiSpItem(
    loaiSp: LoaiSp,
    onClick: (LoaiSp) -> Unit
) {
    // Row tương đương với layout ngang trong item_sanpham.xml
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(loaiSp) }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Ảnh danh mục (Thay cho ImageView + Glide)
        AsyncImage(
            model = loaiSp.images,
            contentDescription = loaiSp.name,
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(8.dp)), // Bo góc nhẹ cho đẹp
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(15.dp))

        // Tên danh mục (Thay cho TextView)
        Text(
            text = loaiSp.name,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}