package com.example.ck_fashionshopadmin.client.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ck_fashionshopadmin.client.components.AoPhongItem
import com.example.ck_fashionshopadmin.client.components.LoadingItem
import com.example.ck_fashionshopadmin.model.SanPhamMoi
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class AoPhongActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val loaiId = intent.getIntExtra("loai", 5)

        setContent {
            val context = LocalContext.current
            val db = FirebaseFirestore.getInstance()

            val sanPhamList = remember { mutableStateListOf<SanPhamMoi>() }
            var isLoading by remember { mutableStateOf(false) }
            var isLastPage by remember { mutableStateOf(false) }
            var lastVisibleDocument by remember { mutableStateOf<DocumentSnapshot?>(null) }

            val gridState = rememberLazyGridState()

            // Hàm load dữ liệu từ Firestore
            fun loadProducts() {
                if (isLoading || isLastPage) return

                isLoading = true
                var query = db.collection("products")
                    .whereEqualTo("loai", loaiId)
                    .orderBy("id", Query.Direction.ASCENDING)
                    .limit(10)

                lastVisibleDocument?.let {
                    query = query.startAfter(it)
                }

                query.get().addOnSuccessListener { documents ->
                    if (documents.isEmpty) {
                        isLastPage = true
                    } else {
                        val newItems = documents.toObjects(SanPhamMoi::class.java)
                        sanPhamList.addAll(newItems)
                        lastVisibleDocument = documents.documents[documents.size() - 1]
                        if (documents.size() < 10) isLastPage = true
                    }
                    isLoading = false
                }.addOnFailureListener {
                    isLoading = false
                    Toast.makeText(context, "Lỗi kết nối server", Toast.LENGTH_SHORT).show()
                }
            }

            LaunchedEffect(Unit) {
                loadProducts()
            }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("DANH SÁCH SẢN PHẨM", fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            IconButton(onClick = { finish() }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = null)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color(0xFFFFF2EB),
                            titleContentColor = Color(0xFFFF5722)
                        )
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(Color(0xFFF5F5F5))
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        state = gridState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        // HIỂN THỊ DANH SÁCH
                        items(sanPhamList) { sp ->
                            AoPhongItem(item = sp) { selected ->
                                // 🔥 SỬA LỖI CLICK: Mở trang Chi Tiết
                                val intent = Intent(context, ChiTietActivity::class.java)
                                intent.putExtra("chitiet", selected)
                                context.startActivity(intent)
                            }
                        }

                        // Hiển thị vòng xoay khi load more
                        if (isLoading && !isLastPage) {
                            item(span = { GridItemSpan(2) }) {
                                LoadingItem()
                            }
                        }

                        // Tự động kích hoạt Load More khi cuộn xuống cuối
                        item {
                            LaunchedEffect(Unit) {
                                if (!isLastPage && !isLoading) {
                                    loadProducts()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}