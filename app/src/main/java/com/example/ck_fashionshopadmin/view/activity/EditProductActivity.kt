package com.example.ck_fashionshopadmin.view.activity

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.firestore.FirebaseFirestore
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class EditProductActivity : ComponentActivity() {
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 🔥 Lấy productId kiểu Long từ intent vì Product.id là Long
        val productIdLong = intent.getLongExtra("productId", -1L)
        
        if (productIdLong == -1L) {
            Toast.makeText(this, "ID sản phẩm không hợp lệ", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContent {
            EditProductScreen(productIdLong)
        }
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
    @Composable
    fun EditProductScreen(productIdLong: Long) {
        // firestoreDocId dùng để lưu ID thực của document trên Firestore (ví dụ: chuỗi ngẫu nhiên "abc123xyz")
        var firestoreDocId by remember { mutableStateOf<String?>(null) }

        // 🔥 COLOR STATE (Đồng bộ với AddProduct)
        val allColors = listOf(
            "#000000", // đen
            "#FFFFFF", // trắng
            "#FF0000", // đỏ
            "#0000FF", // xanh
            "#FFFF00"  // vàng
        )

        val allSizes = listOf("S", "M", "L", "XL", "XXL")

        var name by remember { mutableStateOf("") }
        var brand by remember { mutableStateOf("") }
        var price by remember { mutableStateOf("") }
        var quantity by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        
        var imageUrls by remember { mutableStateOf<List<String>>(emptyList()) }
        var newImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
        
        var selectedSizes by remember { mutableStateOf<List<String>>(emptyList()) }
        var selectedColors by remember { mutableStateOf<List<String>>(emptyList()) }

        var expanded by remember { mutableStateOf(false) }
        val categories = listOf("Thời trang nữ", "Thời trang nam", "Phụ kiện")

        val showSize = category == "Thời trang nam" || category == "Thời trang nữ"
        val showColor = category == "Thời trang nam" || category == "Thời trang nữ" || category == "Phụ kiện"

        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetMultipleContents()
        ) { uris ->
            newImageUris = newImageUris + uris
        }

        // 🔥 FETCH DATA: Tìm document có field "id" (Long) khớp với productIdLong
        LaunchedEffect(Unit) {
            db.collection("products")
                .whereEqualTo("id", productIdLong)
                .get()
                .addOnSuccessListener { querySnapshot ->
                    val doc = querySnapshot.documents.firstOrNull()
                    if (doc != null) {
                        firestoreDocId = doc.id // Quan trọng: lấy Firestore Document ID
                        name = doc.getString("name") ?: ""
                        brand = doc.getString("brand") ?: ""
                        price = (doc.getDouble("price") ?: 0.0).toString()
                        quantity = (doc.getLong("quantity") ?: 0).toString()
                        category = when(doc.getLong("loai")) {
                            1L -> "Thời trang nữ"
                            2L -> "Thời trang nam"
                            else -> "Phụ kiện"
                        }
                        description = doc.getString("description") ?: ""
                        imageUrls = doc.get("images") as? List<String> ?: emptyList()
                        selectedSizes = doc.get("sizes") as? List<String> ?: emptyList()
                        selectedColors = doc.get("colors") as? List<String> ?: emptyList()
                    } else {
                        Toast.makeText(this@EditProductActivity, "Sản phẩm không tồn tại", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this@EditProductActivity, "Lỗi: ${it.message}", Toast.LENGTH_SHORT).show()
                    finish()
                }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFDE4EC))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // 🔥 HEADER
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ArrowBack, null,
                        modifier = Modifier.clickable { finish() })
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Chỉnh sửa sản phẩm", fontSize = 20.sp)
                        Text("Cập nhật thông tin chi tiết sản phẩm",
                            fontSize = 13.sp,
                            color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 🔥 CARD FORM
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Thông tin cơ bản", fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        // 🔥 IMAGE DISPLAY
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .border(1.dp, Color(0xFFFFCDD2), RoundedCornerShape(16.dp))
                                .clickable { launcher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            if (imageUrls.isEmpty() && newImageUris.isEmpty()) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Image, contentDescription = null, tint = Color(0xFFE91E63))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Nhấn để chọn ảnh")
                                }
                            } else {
                                LazyRow(
                                    modifier = Modifier.fillMaxSize().padding(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Hiển thị ảnh cũ (có nút xóa)
                                    items(imageUrls) { url ->
                                        Box {
                                            Image(
                                                painter = rememberAsyncImagePainter(url),
                                                contentDescription = null,
                                                modifier = Modifier.fillParentMaxHeight().aspectRatio(1f).clip(RoundedCornerShape(12.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                            IconButton(
                                                onClick = { imageUrls = imageUrls - url },
                                                modifier = Modifier.align(Alignment.TopEnd).size(24.dp).background(Color.Red.copy(alpha = 0.7f), CircleShape)
                                            ) {
                                                Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                    // Hiển thị ảnh mới (có nút xóa)
                                    items(newImageUris) { uri ->
                                        Box {
                                            Image(
                                                painter = rememberAsyncImagePainter(uri),
                                                contentDescription = null,
                                                modifier = Modifier.fillParentMaxHeight().aspectRatio(1f).clip(RoundedCornerShape(12.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                            IconButton(
                                                onClick = { newImageUris = newImageUris - uri },
                                                modifier = Modifier.align(Alignment.TopEnd).size(24.dp).background(Color.Red.copy(alpha = 0.7f), CircleShape)
                                            ) {
                                                Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        @Composable
                        fun CustomField(
                            label: String,
                            value: String,
                            onChange: (String) -> Unit,
                            icon: ImageVector,
                            keyboard: KeyboardType = KeyboardType.Text
                        ) {
                            Text(label, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = value,
                                onValueChange = onChange,
                                leadingIcon = { Icon(icon, null) },
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = keyboard),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFFFF80AB),
                                    unfocusedBorderColor = Color(0xFFE0E0E0)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        CustomField("Tên sản phẩm *", name, { name = it }, Icons.Default.Label)
                        CustomField("Thương hiệu *", brand, { brand = it }, Icons.Default.Star)
                        CustomField("Giá bán *", price, { price = it }, Icons.Default.AttachMoney, KeyboardType.Number)

                        // 🔥 CATEGORY
                        Text("Danh mục *", fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = category,
                                onValueChange = {},
                                readOnly = true,
                                placeholder = { Text("Chọn danh mục") },
                                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                categories.forEach {
                                    DropdownMenuItem(
                                        text = { Text(it) },
                                        onClick = {
                                            category = it
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // 🔥 SIZE SELECTION
                        if (showSize) {
                            Text("Chọn size", fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                allSizes.forEach { size ->
                                    val isSelected = selectedSizes.contains(size)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(if (isSelected) Color(0xFFE91E63) else Color(0xFFF8BBD0))
                                            .clickable {
                                                selectedSizes = if (isSelected) selectedSizes - size else selectedSizes + size
                                            }
                                            .padding(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Text(text = size, color = if (isSelected) Color.White else Color.Black)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // 🔥 COLOR SELECTION
                        if (showColor) {
                            Text("Chọn màu", fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                allColors.forEach { color ->
                                    val isSelected = selectedColors.contains(color)
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(getColorPreview(color))
                                            .border(
                                                width = if (isSelected) 3.dp else 1.dp,
                                                color = if (isSelected) Color(0xFFE91E63) else Color.Gray,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                selectedColors = if (isSelected) selectedColors - color else selectedColors + color
                                            }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        CustomField("Số lượng tồn kho *", quantity, { quantity = it }, Icons.Default.Inventory, KeyboardType.Number)

                        // 🔥 DESCRIPTION
                        Text("Mô tả sản phẩm", fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 🔥 UPDATE BUTTON
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFF4081), Color(0xFFE91E63))))
                        .clickable {
                            val docId = firestoreDocId
                            if (name.isBlank() || brand.isBlank() || price.isBlank() || quantity.isBlank() || category.isBlank() || docId == null) {
                                Toast.makeText(this@EditProductActivity, "Vui lòng nhập đủ thông tin và chờ tải dữ liệu", Toast.LENGTH_SHORT).show()
                                return@clickable
                            }

                            val finalImageUrls = imageUrls.toMutableList()
                            if (newImageUris.isEmpty()) {
                                updateProduct(docId, name, brand, price, quantity, category, description, selectedSizes, selectedColors, finalImageUrls, showSize, showColor)
                            } else {
                                var uploadedCount = 0
                                newImageUris.forEach { uri ->
                                    uploadToCloudinary(this@EditProductActivity, uri,
                                        onSuccess = { imageUrl ->
                                            finalImageUrls.add(imageUrl)
                                            uploadedCount++
                                            if (uploadedCount == newImageUris.size) {
                                                runOnUiThread {
                                                    updateProduct(docId, name, brand, price, quantity, category, description, selectedSizes, selectedColors, finalImageUrls, showSize, showColor)
                                                }
                                            }
                                        },
                                        onError = { error ->
                                            runOnUiThread { Toast.makeText(this@EditProductActivity, error, Toast.LENGTH_LONG).show() }
                                        }
                                    )
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Cập nhật sản phẩm", color = Color.White)
                }
            }
        }
    }

    private fun updateProduct(
        docId: String,
        name: String,
        brand: String,
        price: String,
        quantity: String,
        category: String,
        description: String,
        selectedSizes: List<String>,
        selectedColors: List<String>,
        imageUrls: List<String>,
        showSize: Boolean,
        showColor: Boolean
    ) {
        val updateData = hashMapOf(
            "name" to name,
            "brand" to brand,
            "price" to price.toDouble(),
            "quantity" to quantity.toInt(),
            "loai" to when(category) {
                "Thời trang nữ" -> 1L
                "Thời trang nam" -> 2L
                else -> 3L
            },
            "description" to description,
            "sizes" to if (showSize) selectedSizes else emptyList(),
            "colors" to if (showColor) selectedColors else emptyList(),
            "images" to imageUrls
        )

        db.collection("products").document(docId)
            .update(updateData as Map<String, Any>)
            .addOnSuccessListener {
                Toast.makeText(this@EditProductActivity, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this@EditProductActivity, "Lỗi: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun uploadToCloudinary(context: Context, uri: Uri, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes() ?: throw Exception("Không thể đọc file")
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", "image.jpg", bytes.toRequestBody("image/*".toMediaTypeOrNull()))
                .addFormDataPart("upload_preset", "android_upload")
                .build()
            val request = Request.Builder()
                .url("https://api.cloudinary.com/v1_1/dvit20i8s/image/upload")
                .post(requestBody)
                .build()
            OkHttpClient().newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) { onError(e.message ?: "Upload lỗi") }
                override fun onResponse(call: Call, response: Response) {
                    val body = response.body?.string()
                    val json = JSONObject(body!!)
                    if (json.has("secure_url")) onSuccess(json.getString("secure_url"))
                    else onError("Upload fail: ${json.optString("error")}")
                }
            })
        } catch (e: Exception) { onError(e.message ?: "Lỗi đọc ảnh") }
    }

    private fun getColorPreview(hex: String): Color {
        return try {
            Color(android.graphics.Color.parseColor(hex))
        } catch (e: Exception) {
            Color.Gray
        }
    }
}
