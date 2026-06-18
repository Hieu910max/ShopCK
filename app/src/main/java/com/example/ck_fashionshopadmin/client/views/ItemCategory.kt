package com.example.ck_fashionshopadmin.client.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ck_fashionshopadmin.model.LoaiSp
@Composable
fun ItemCategory(
    loai: LoaiSp,
    onClick: (LoaiSp) -> Unit = {}
) {

    Column(
        modifier = Modifier
            .width(75.dp)
            .clickable { onClick(loai) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // 🔥 ICON TRÒN HỒNG NHẠT (CUTE NHƯNG SANG)
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(
                    color = Color(0xFFFFEEF3), // ⭐ HỒNG PASTEL
                    shape = RoundedCornerShape(50)
                ),
            contentAlignment = Alignment.Center
        ) {

            AsyncImage(
                model = loai.images,
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 🔥 TEXT HỒNG NHẸ (KHÔNG GẮT)
        Text(
            text = loai.name,
            fontSize = 12.sp,
            color = Color(0xFFD81B60), // hồng chính nhưng không quá đậm
            maxLines = 1
        )
    }
}