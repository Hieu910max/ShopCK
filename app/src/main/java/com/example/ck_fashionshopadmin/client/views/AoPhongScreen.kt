package com.example.ck_fashionshopadmin.client.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ck_fashionshopadmin.model.SanPhamMoi
import com.example.ck_fashionshopadmin.client.components.AoPhongItem
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObjects

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AoPhongScreen(onBack: () -> Unit) {

    var list by remember { mutableStateOf(listOf<SanPhamMoi>()) }
    var isLoading by remember { mutableStateOf(true) }

    val loaiAoPhong = 5

    LaunchedEffect(Unit) {
        val db = FirebaseFirestore.getInstance()

        db.collection("products")
            .whereEqualTo("loai", loaiAoPhong)
            .get()
            .addOnSuccessListener {
                list = it.toObjects(SanPhamMoi::class.java)
                isLoading = false
            }
            .addOnFailureListener {
                isLoading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Áo Phông 💖", fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFFF0F5),
                    titleContentColor = Color(0xFFD81B60),
                    navigationIconContentColor = Color(0xFFD81B60)
                )
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFFFF5F7))
        ) {

            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFFD81B60)
                    )
                }

                list.isEmpty() -> {
                    Text(
                        "Không có sản phẩm 😢",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(list) { item ->
                            AoPhongItemPro(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AoPhongItemPro(item: SanPhamMoi) {

    Card(
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {

            // 🔥 ẢNH
            Box {
                AsyncImage(
                    model = item.hinhanh,
                    contentDescription = null,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                // SALE
                Text(
                    "-20%",
                    color = Color.White,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .padding(6.dp)
                        .background(Color(0xFFE91E63), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {

                Text(
                    text = item.tensanpham,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 2,
                    color = Color(0xFF333333)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "%,d đ".format(item.giasp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD81B60)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "⭐ 4.9 | Đã bán 1.5k",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            // ❤️ TIM
            Text(
                "❤",
                color = Color(0xFFE91E63),
                modifier = Modifier.align(Alignment.Top)
            )
        }
    }
}