package com.example.ck_fashionshopadmin.view.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ck_fashionshopadmin.controller.ProductController
import com.example.ck_fashionshopadmin.model.Product
import com.example.ck_fashionshopadmin.view.components.ProductItem
import com.google.firebase.firestore.FirebaseFirestore

class ProductActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var selectedCategory by remember { mutableStateOf("Tất cả") }
            var searchText by remember { mutableStateOf("") }
            val controller = ProductController()
            val context = LocalContext.current
            var products by remember {
                mutableStateOf(listOf<Product>())
            }
            var productToDelete by remember {
                mutableStateOf<Product?>(null)
            }
            val filteredList = products.filter {
                val matchSearch = it.name.contains(searchText, true)
                val matchCategory = selectedCategory == "Tất cả" ||
                        (selectedCategory == "Thời trang nữ" && it.loai == 1L) ||
                        (selectedCategory == "Thời trang nam" && it.loai == 2L) ||
                        (selectedCategory == "Phụ kiện" && it.loai == 3L)
                matchSearch && matchCategory
            }
            val categories = listOf(
                "Tất cả",
                "Thời trang nữ",
                "Thời trang nam",
                "Phụ kiện"
            )
            
            DisposableEffect(Unit) {
                val listener = controller.listenProducts(
                    onChange = { products = it },
                    onError = { println(it) }
                )
                onDispose { listener.remove() }
            }

            Column {
                // HEADER
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.clickable { finish() }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Quản lý sản phẩm",
                        fontSize = 20.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }

                // SEARCH
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text("Tìm kiếm sản phẩm...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                )

                // CATEGORIES
                LazyRow(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categories) { category ->
                        val isSelected = category == selectedCategory
                        Text(
                            text = category,
                            modifier = Modifier
                                .background(
                                    if (isSelected) Color(0xFFFCE4EC) else Color.Transparent,
                                    RoundedCornerShape(50)
                                )
                                .clickable { selectedCategory = category }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            color = if (isSelected) Color(0xFFD81B60) else Color.Gray
                        )
                    }
                }

                // ADD BUTTON
                Button(
                    onClick = {
                        context.startActivity(Intent(context, AddProductActivity::class.java))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFCE4EC)),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text("+ Thêm sản phẩm mới", color = Color(0xFFD81B60))
                }

                // LIST
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    items(filteredList) { product ->
                        ProductItem(
                            product = product,
                            onEditClick = {
                                val intent = Intent(context, EditProductActivity::class.java)
                                intent.putExtra("productId", product.id)
                                context.startActivity(intent)
                            },
                            onDeleteClick = { productToDelete = product }
                        )
                    }
                }
            }

            // DELETE DIALOG
            if (productToDelete != null) {
                AlertDialog(
                    onDismissRequest = { productToDelete = null },
                    title = { Text("Xóa sản phẩm?") },
                    text = { Text("Bạn có chắc chắn muốn xóa sản phẩm này? Hành động này không thể hoàn tác.") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val db = FirebaseFirestore.getInstance()
                                val docId = productToDelete?.docId
                                
                                if (!docId.isNullOrEmpty()) {
                                    // 🔥 Sử dụng docId trực tiếp (nhanh và chính xác nhất)
                                    db.collection("products")
                                        .document(docId)
                                        .delete()
                                        .addOnSuccessListener {
                                            productToDelete = null
                                            Toast.makeText(context, "Đã xóa sản phẩm thành công", Toast.LENGTH_SHORT).show()
                                        }
                                        .addOnFailureListener { e ->
                                            Toast.makeText(context, "Lỗi khi xóa: ${e.message}", Toast.LENGTH_SHORT).show()
                                        }
                                } else {
                                    // Fallback: Tìm document theo trường "id" nếu docId bị trống
                                    db.collection("products")
                                        .whereEqualTo("id", productToDelete!!.id)
                                        .get()
                                        .addOnSuccessListener { querySnapshot ->
                                            val doc = querySnapshot.documents.firstOrNull()
                                            if (doc != null) {
                                                doc.reference.delete()
                                                    .addOnSuccessListener {
                                                        productToDelete = null
                                                        Toast.makeText(context, "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show()
                                                    }
                                            } else {
                                                productToDelete = null
                                                Toast.makeText(context, "Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        .addOnFailureListener {
                                            Toast.makeText(context, "Lỗi kết nối", Toast.LENGTH_SHORT).show()
                                        }
                                }
                            }
                        ) {
                            Text("Xóa", color = Color.Red)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { productToDelete = null }) {
                            Text("Hủy")
                        }
                    }
                )
            }
        }
    }
}
