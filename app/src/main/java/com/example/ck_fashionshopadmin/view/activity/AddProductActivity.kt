package com.example.ck_fashionshopadmin.view.activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
//import androidx.compose.ui.text.input.KeyboardOptions
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.storage.FirebaseStorage
import androidx.compose.ui.layout.ContentScale
import android.content.Context
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.ExperimentalLayoutApi

import androidx.compose.material3.AssistChip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
class AddProductActivity : ComponentActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AddProductScreen()
        }
    }

    @OptIn(
        ExperimentalMaterial3Api::class,
        ExperimentalLayoutApi::class
    )
    @Composable
    fun AddProductScreen() {

        // 🔥 COLOR STATE
        val allColors = listOf(
            "#000000", // đen
            "#FFFFFF", // trắng
            "#FF0000", // đỏ
            "#0000FF", // xanh
            "#FFFF00"  // vàng
        )

        var selectedColors by remember {
            mutableStateOf<List<String>>(emptyList())
        }

        val allSizes = listOf("S", "M", "L", "XL", "XXL")

        var selectedSizes by remember {
            mutableStateOf<List<String>>(emptyList())
        }

        var imageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
        var name by remember { mutableStateOf("") }
        var brand by remember { mutableStateOf("") }
        var price by remember { mutableStateOf("") }
      //  var stock by remember { mutableStateOf("") }
        var quantity by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("") }
        val showSize = category == "Thời trang nam" ||
                category == "Thời trang nữ"


        val showColor = category == "Thời trang nam" ||
                category == "Thời trang nữ" ||
                category == "Phụ kiện"
        var description by remember { mutableStateOf("") }

        var expanded by remember { mutableStateOf(false) }

        val categories = listOf(
            "Thời trang nữ",
            "Thời trang nam",
            "Phụ kiện"
        )
        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetMultipleContents()
        ) { uris ->
            imageUris = imageUris + uris
        }
        // 🔥 BACKGROUND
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
                        Text("Thêm sản phẩm", fontSize = 20.sp)
                        Text("Nhập thông tin chi tiết để thêm sản phẩm mới",
                            fontSize = 13.sp,
                            color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 🔥 CARD FORM (QUAN TRỌNG NHẤT)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {

                    Column(modifier = Modifier.padding(16.dp)) {

                        Text("Thông tin cơ bản", fontSize = 16.sp)

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .border(
                                    1.dp,
                                    Color(0xFFFFCDD2),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    launcher.launch("image/*") // 🔥 mở thư viện
                                },
                            contentAlignment = Alignment.Center
                        ) {

                            Column {

                                // 🔥 NÚT CHỌN ẢNH
                                if (imageUris.isEmpty()) {

                                    // 🔥 CHƯA CÓ ẢNH
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.Image, contentDescription = null, tint = Color(0xFFE91E63))
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("Nhấn để chọn ảnh")
                                    }

                                } else {

                                    // 🔥 CÓ ẢNH → HIỂN THỊ TRONG KHUNG
                                    LazyRow(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(imageUris) { uri ->
                                            Box(modifier = Modifier.fillParentMaxHeight().aspectRatio(1f)) {
                                                Image(
                                                    painter = rememberAsyncImagePainter(uri),
                                                    contentDescription = null,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .clip(RoundedCornerShape(12.dp)),
                                                    contentScale = ContentScale.Crop
                                                )
                                                // 🔥 Nút X để xóa ảnh chọn nhầm
                                                IconButton(
                                                    onClick = { imageUris = imageUris - uri },
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(4.dp)
                                                        .size(24.dp)
                                                        .background(Color.Red.copy(alpha = 0.7f), CircleShape)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Close,
                                                        contentDescription = "Xóa ảnh",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // 🔥 FIELD FUNCTION (tái sử dụng cho đẹp)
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
                        CustomField(
                            "Thương hiệu *",
                            brand,
                            { brand = it },
                            Icons.Default.Star
                        )
                        CustomField("Giá bán *", price, { price = it }, Icons.Default.AttachMoney, KeyboardType.Number)

                        // 🔥 CATEGORY
                        Text("Danh mục *", fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(6.dp))

                        ExposedDropdownMenuBox(

                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        )
                        {

                            OutlinedTextField(
                                value = category,
                                onValueChange = {},
                                readOnly = true,
                                placeholder = { Text("Chọn danh mục") },
                                trailingIcon = {
                                    Icon(Icons.Default.ArrowDropDown, null)
                                },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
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

//
//                        if (showSize) {
//                            Text("👉 Có SIZE", color = Color.Red)
//                        }
//
//                        if (showColor) {
//                            Text("👉 Có MÀU", color = Color.Blue)
//                        }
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
                                        .background(
                                            if (isSelected) Color(0xFFE91E63)
                                            else Color(0xFFF8BBD0)
                                        )
                                        .clickable {

                                            selectedSizes =
                                                if (isSelected) {
                                                    selectedSizes - size
                                                } else {
                                                    selectedSizes + size
                                                }
                                        }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = size,
                                        color = if (isSelected) Color.White else Color.Black
                                    )
                                }
                            }

                            val allColors = listOf(
                                Color.Black,
                                Color.White,
                                Color.Red,
                                Color.Blue,
                                Color.Green,
                                Color.Yellow
                            )

                            var selectedColors by remember {
                                mutableStateOf<List<Color>>(emptyList())
                            }

                        }
// xoá cục này luôn à

                        Spacer(modifier = Modifier.height(12.dp))



                        Text("Chọn màu", fontSize = 13.sp)

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            allColors.forEach { color ->

                                val isSelected =
                                    selectedColors.contains(color)

                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(getColorPreview(color))
                                        .border(
                                            width = if (isSelected) 3.dp else 1.dp,
                                            color =
                                                if (isSelected)
                                                    Color(0xFFE91E63)
                                                else
                                                    Color.Gray,
                                            shape = CircleShape
                                        )
                                        .clickable {

                                            selectedColors =
                                                if (isSelected) {
                                                    selectedColors - color
                                                } else {
                                                    selectedColors + color
                                                }
                                        }
                                )
                            }
                        }

                        CustomField("Số lượng tồn kho *", quantity, { quantity = it }, Icons.Default.Inventory, KeyboardType.Number)

                        // 🔥 DESCRIPTION
                        Text("Mô tả sản phẩm", fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            shape = RoundedCornerShape(12.dp)
                        )



                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 🔥 BUTTON ĐẸP
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFF4081), Color(0xFFE91E63))
                            )
                        )
                        .clickable {

                            // 🔥 1. VALIDATE
                            if (
                                name.isBlank() ||
                                brand.isBlank() ||
                                price.isBlank() ||
                                quantity.isBlank() ||
                                category.isBlank()
                            ) {
                                Toast.makeText(this@AddProductActivity, "Nhập đủ thông tin", Toast.LENGTH_SHORT).show()
                                return@clickable
                            }

                            // 🔥 2. CHECK ẢNH
                            if (imageUris.isEmpty()){
                                Toast.makeText(this@AddProductActivity, "Chọn ảnh trước", Toast.LENGTH_SHORT).show()
                                return@clickable
                            }

                            // 🔥 3. TẠO ID
                           // val productRef = db.collection("products").document()
                            // 🔥 TẠO ID LONG
                            val productId = System.currentTimeMillis()
                           // val displayId = "SP" + System.currentTimeMillis().toString().takeLast(6)

                            // 🔥 4. UPLOAD ẢNH
                            // 🔥 4. UPLOAD NHIỀU ẢNH
                            val uploadedUrls = mutableListOf<String>()
                            var uploadedCount = 0

                            imageUris.forEach { uri ->

                                uploadToCloudinary(
                                    this@AddProductActivity,
                                    uri,
                                    onSuccess = { imageUrl ->

                                        uploadedUrls.add(imageUrl)
                                        uploadedCount++

                                        // 🔥 Khi upload xong TẤT CẢ ảnh
                                        if (uploadedCount == imageUris.size) {

                                            runOnUiThread {

                                                val product = hashMapOf(

                                                    "id" to System.currentTimeMillis(),

                                                    "name" to name,

                                                    "brand" to brand,

                                                    "description" to description,

                                                    "price" to price.toDouble(),

                                                    "quantity" to quantity.toInt(),

                                                    "loai" to when(category) {

                                                        "Thời trang nữ" -> 1L

                                                        "Thời trang nam" -> 2L

                                                        else -> 3L
                                                    },

                                                    "sizes" to
                                                            if (showSize)
                                                                selectedSizes
                                                            else
                                                                emptyList<String>(),

                                                    "colors" to
                                                            if (showColor)
                                                                selectedColors
                                                            else
                                                                emptyList<String>(),

                                                    "images" to uploadedUrls,

                                                    "rating" to 0.0,

                                                    "reviews" to emptyList<String>(),

                                                    "createdAt" to
                                                            com.google.firebase.Timestamp.now(),
                                                    "category" to category
                                                )

                                                db.collection("products")
                                                    .add(product)
                                                    .addOnSuccessListener {
                                                        Toast.makeText(this@AddProductActivity, "Thêm thành công", Toast.LENGTH_SHORT).show()
                                                        finish()
                                                    }
                                                    .addOnFailureListener {
                                                        Toast.makeText(this@AddProductActivity, it.message, Toast.LENGTH_SHORT).show()
                                                    }
                                            }
                                        }
                                    },
                                    onError = {
                                        runOnUiThread {
                                            Toast.makeText(this@AddProductActivity, it, Toast.LENGTH_LONG).show()
                                        }
                                    }
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Lưu sản phẩm", color = Color.White)
                }
            }
        }
    }
    fun uploadToCloudinary(
        context: Context,
        uri: Uri,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()

            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "file",
                    "image.jpg",
                    bytes!!.toRequestBody("image/*".toMediaTypeOrNull())
                )
                .addFormDataPart("upload_preset", "android_upload")
                .build()

            val request = Request.Builder()
                .url("https://api.cloudinary.com/v1_1/dvit20i8s/image/upload")
                .post(requestBody)
                .build()

            OkHttpClient().newCall(request).enqueue(object : Callback {

                override fun onFailure(call: Call, e: IOException) {
                    onError(e.message ?: "Upload lỗi")
                }

                override fun onResponse(call: Call, response: Response) {

                    val body = response.body?.string()

                    println("🔥 CLOUDINARY RESPONSE: $body")

                    val json = JSONObject(body!!)

                    if (json.has("secure_url")) {
                        val imageUrl = json.getString("secure_url")
                        onSuccess(imageUrl)
                    } else {
                        val errorMsg = json.toString()
                        onError("Upload fail: $errorMsg")
                    }
                }
            })

        } catch (e: Exception) {
            onError(e.message ?: "Lỗi đọc ảnh")
        }
    }
    fun getColorPreview(hex: String): Color {

        return try {

            Color(android.graphics.Color.parseColor(hex))

        } catch (e: Exception) {

            Color.Gray
        }
    }
}
