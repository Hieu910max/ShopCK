package com.example.ck_fashionshopadmin.client.views

import android.graphics.Color.parseColor
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ck_fashionshopadmin.client.utils.CloudinaryUtils
import com.example.ck_fashionshopadmin.controller.*
import com.example.ck_fashionshopadmin.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.Image
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProductDetailScreen(
    productId: String,
    navController: NavController,
    productController: ProductController = remember { ProductController() }
) {

    var product by remember { mutableStateOf<Product?>(null) }

    var selectedSize by remember { mutableStateOf<String?>(null) }
    var selectedColor by remember { mutableStateOf<String?>(null) }
    var quantity by remember { mutableStateOf(1) }

    var reviewText by remember { mutableStateOf("") }
    var reviewRating by remember { mutableStateOf(5f) }
    var reviews by remember { mutableStateOf<List<Review>>(emptyList()) }
    var selectedImages by remember { mutableStateOf<List<Uri>>(emptyList()) }

    val userController = remember { UserController() }
    val reviewController = remember { ReviewController() }
    val favoriteController = remember { FavoriteController() }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var isFavorite by remember { mutableStateOf(false) }

    // 🔥 Tính toán rating trung bình từ danh sách reviews
    val averageRating = remember(reviews) {
        if (reviews.isNotEmpty()) {
            reviews.map { it.rating }.average().toFloat()
        } else {
            product?.rating ?: 0f
        }
    }

    val Pink = Color(0xFFFFB3C1)
    val PinkDark = Color(0xFFFF8FAB)
    val Bg = Color(0xFFFFF1F4)
    val Dark = Color(0xFF3A3A3A)

    var currentUser by remember {
        mutableStateOf<com.example.ck_fashionshopadmin.model.User?>(null)
    }

    LaunchedEffect(productId) {

        currentUser = userController.getCurrentUser()

        productController.listenToProducts(
            onSuccess = {
                val idLong = productId.toLongOrNull()
                product = productController.products.find { it.id == idLong }

                product?.let {
                    favoriteController.isFavorite(it.id) { favorite ->
                        isFavorite = favorite
                    }
                }
            },
            onError = {}
        )

        reviewController.getReviews(productId.toLongOrNull() ?: 0) {
            reviews = it
        }
    }

    product?.let { prod ->

        val images =
            if (prod.images.isNotEmpty()) prod.images else listOf("")

        val pagerState =
            rememberPagerState(pageCount = { images.size })

        val context = LocalContext.current

        val imagePicker =
            rememberLauncherForActivityResult(
                ActivityResultContracts.GetMultipleContents()
            ) { uris ->
                selectedImages = uris
            }

        Scaffold(
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState)
            },
            containerColor = Bg
        ) { paddingValues ->

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Bg)
            ) {

                // ================= IMAGE SLIDER =================

                item {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                    ) {

                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->

                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {

                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(images[page])
                                        .size(1200)
                                        .crossfade(true)
                                        .build(),

                                    contentDescription = null,

                                    contentScale = ContentScale.Crop,

                                    modifier = Modifier
                                        .fillMaxWidth(0.92f)
                                        .height(300.dp)
                                        .shadow(
                                            18.dp,
                                            RoundedCornerShape(30.dp)
                                        )
                                        .clip(RoundedCornerShape(30.dp))
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.92f)
                                        .height(300.dp)
                                        .clip(RoundedCornerShape(30.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.Transparent,
                                                    Pink.copy(alpha = 0.08f),
                                                    Pink.copy(alpha = 0.18f)
                                                )
                                            )
                                        )
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                navController.popBackStack()
                            },

                            modifier = Modifier
                                .padding(18.dp)
                                .size(48.dp)
                                .shadow(12.dp, CircleShape)
                                .background(
                                    Color.White.copy(alpha = 0.95f),
                                    CircleShape
                                )
                                .align(Alignment.TopStart)
                        ) {

                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = null,
                                tint = Dark
                            )
                        }

                        IconButton(
                            onClick = {

                                if (isFavorite) {

                                    favoriteController.removeFavorite(prod.id)
                                    isFavorite = false

                                } else {

                                    favoriteController.addFavorite(
                                        Favorite(
                                            userId =
                                                com.google.firebase.auth.FirebaseAuth
                                                    .getInstance()
                                                    .currentUser?.uid ?: "",

                                            productId = prod.id,
                                            productName = prod.name,
                                            productPrice = prod.price,

                                            productImage =
                                                prod.images.firstOrNull() ?: ""
                                        )
                                    )

                                    isFavorite = true
                                }
                            },

                            modifier = Modifier
                                .padding(18.dp)
                                .size(48.dp)
                                .shadow(12.dp, CircleShape)
                                .background(
                                    Color.White.copy(alpha = 0.95f),
                                    CircleShape
                                )
                                .align(Alignment.TopEnd)
                        ) {

                            Icon(
                                imageVector =
                                    if (isFavorite)
                                        Icons.Default.Favorite
                                    else
                                        Icons.Default.FavoriteBorder,

                                contentDescription = null,

                                tint =
                                    if (isFavorite)
                                        PinkDark
                                    else
                                        Dark
                            )
                        }
                    }
                }

                // ================= CONTENT =================

                item {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 20.dp,
                                shape = RoundedCornerShape(
                                    topStart = 35.dp,
                                    topEnd = 35.dp
                                )
                            )
                            .clip(
                                RoundedCornerShape(
                                    topStart = 35.dp,
                                    topEnd = 35.dp
                                )
                            )
                            .background(Color.White)
                            .padding(22.dp)
                    ) {

                        // TITLE

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {

                            Text(
                                text = prod.name,
                                modifier = Modifier.weight(1f),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Dark,
                                maxLines = 2
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFFFF4D6))
                                    .padding(
                                        horizontal = 10.dp,
                                        vertical = 6.dp
                                    ),

                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Icon(
                                    Icons.Default.Star,
                                    null,
                                    tint = Color(0xFFFFB800),
                                    modifier = Modifier.size(16.dp)
                                )

                                Spacer(modifier = Modifier.width(4.dp))

                                // 🔥 Hiển thị rating trung bình thực tế
                                Text(
                                    text = if (reviews.isNotEmpty()) "%.1f".format(averageRating) else "${prod.rating}",
                                    fontWeight = FontWeight.Bold,
                                    color = Dark,
                                    fontSize = 14.sp
                                )
                                
                                if (reviews.isNotEmpty()) {
                                    Text(
                                        text = " (${reviews.size})",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            prod.description,
                            color = Color.Gray,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "%,.0f đ".format(prod.price),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = PinkDark
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // SIZE

                        Text(
                            "Kích thước",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(top = 10.dp)
                        ) {

                            prod.sizes.forEach { size ->

                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selectedSize == size)
                                                PinkDark
                                            else
                                                Color(0xFFF5F5F5)
                                        )
                                        .clickable {
                                            selectedSize = size
                                        },

                                    contentAlignment = Alignment.Center
                                ) {

                                    Text(
                                        size,
                                        fontWeight = FontWeight.Bold,
                                        color =
                                            if (selectedSize == size)
                                                Color.White
                                            else
                                                Color.Black
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // COLORS

                        if (prod.colors.isNotEmpty()) {

                            Text(
                                "Màu sắc",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(top = 10.dp)
                            ) {

                                prod.colors.forEach { hex ->

                                    val color = try {
                                        Color(parseColor(hex))
                                    } catch (e: Exception) {
                                        Color.Gray
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(
                                                width =
                                                    if (selectedColor == hex)
                                                        2.dp
                                                    else
                                                        0.dp,

                                                color =
                                                    if (selectedColor == hex)
                                                        Dark
                                                    else
                                                        Color.Transparent,

                                                shape = CircleShape
                                            )
                                            .clickable {
                                                selectedColor = hex
                                            }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            // QUANTITY BOX
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xFFF8F8F8))
                                    .border(
                                        1.dp,
                                        Color(0xFFEAEAEA),
                                        RoundedCornerShape(18.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp),

                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                IconButton(
                                    onClick = {
                                        if (quantity > 1) quantity--
                                    },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(
                                            Color.White,
                                            CircleShape
                                        )
                                ) {

                                    Icon(
                                        Icons.Default.Remove,
                                        contentDescription = null,
                                        tint = Dark
                                    )
                                }

                                Text(
                                    text = quantity.toString(),
                                    modifier = Modifier.padding(horizontal = 18.dp),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Dark
                                )

                                IconButton(
                                    onClick = {
                                        if (quantity < prod.quantity) quantity++
                                    },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(
                                            PinkDark,
                                            CircleShape
                                        )
                                ) {

                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                            }

                            // TOTAL PRICE
                            Column(
                                horizontalAlignment = Alignment.End
                            ) {

                                Text(
                                    text = "Tổng tiền",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )

                                Text(
                                    text = "%,.0f đ".format(prod.price * quantity),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PinkDark
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        // ================= REVIEW =================

                        Divider()

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "Đánh giá sản phẩm",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFF9F9F9)
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    "Bạn thấy sản phẩm này thế nào?",
                                    fontWeight = FontWeight.Medium
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {

                                    (1..5).forEach { star ->

                                        IconButton(
                                            onClick = {
                                                reviewRating = star.toFloat()
                                            }
                                        ) {

                                            Icon(
                                                imageVector =
                                                    if (star <= reviewRating)
                                                        Icons.Default.Star
                                                    else
                                                        Icons.Outlined.StarOutline,

                                                contentDescription = null,

                                                tint =
                                                    if (star <= reviewRating)
                                                        Color(0xFFFFB800)
                                                    else
                                                        Color.LightGray
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = reviewText,

                                    onValueChange = {
                                        reviewText = it
                                    },

                                    modifier = Modifier.fillMaxWidth(),

                                    placeholder = {
                                        Text("Nhập đánh giá...")
                                    }
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // PICK IMAGE + BUTTON

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Surface(
                                        onClick = {
                                            imagePicker.launch("image/*")
                                        },

                                        shape = RoundedCornerShape(8.dp),

                                        color = Color.White,

                                        border = BorderStroke(
                                            1.dp,
                                            Color.LightGray
                                        )
                                    ) {

                                        Row(
                                            modifier = Modifier.padding(
                                                horizontal = 12.dp,
                                                vertical = 8.dp
                                            ),

                                            verticalAlignment =
                                                Alignment.CenterVertically
                                        ) {

                                            Icon(
                                                Icons.Default.AddPhotoAlternate,
                                                null,
                                                tint = Color.Gray
                                            )

                                            Spacer(modifier = Modifier.width(4.dp))

                                            Text(
                                                "Ảnh",
                                                color = Color.Gray
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.weight(1f))

                                    Button(
                                        onClick = {

                                            val user =
                                                com.google.firebase.auth.FirebaseAuth
                                                    .getInstance()
                                                    .currentUser

                                            if (user == null) return@Button

                                            if (reviewText.isBlank()) {

                                                scope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        "Vui lòng nhập đánh giá"
                                                    )
                                                }

                                                return@Button
                                            }

                                            scope.launch {

                                                try {

                                                    val imageUrls = if (selectedImages.isNotEmpty()) {
                                                        // Thêm log để kiểm tra số lượng ảnh bắt đầu upload
                                                        android.util.Log.d("ReviewDebug", "Bắt đầu upload ${selectedImages.size} ảnh")
                                                        CloudinaryUtils.uploadImages(context, selectedImages)
                                                    } else {
                                                        emptyList()
                                                    }

                                                    reviewController.addReview(
                                                        review = Review(
                                                            productId = prod.id,
                                                            userId = user.uid,

                                                            userName =
                                                                currentUser?.name
                                                                    ?: "User",

                                                            userAvatar =
                                                                currentUser?.photoUrl
                                                                    ?: "",

                                                            rating = reviewRating,

                                                            comment = reviewText,

                                                            // 🔥 Sửa imagesUrl thành imageUrls để khớp với model
                                                            imageUrls = imageUrls,
                                                            createdAt = System.currentTimeMillis()
                                                        ),

                                                        onSuccess = {

                                                            reviewText = ""
                                                            reviewRating = 5f
                                                            selectedImages =
                                                                emptyList()

                                                            scope.launch {
                                                                snackbarHostState.showSnackbar(
                                                                    "Đánh giá thành công 💖"
                                                                )
                                                            }
                                                        },

                                                        onError = {

                                                            scope.launch {
                                                                snackbarHostState.showSnackbar(
                                                                    it
                                                                )
                                                            }
                                                        }
                                                    )

                                                } catch (e: Exception) {
                                                    android.util.Log.e(
                                                        "ReviewError",
                                                        "Error: ${e.message}"
                                                    )
                                                    scope.launch {
                                                        val errorMsg =
                                                            e.message ?: "Lỗi không xác định"
                                                        if (errorMsg.contains("Cloudinary")) {
                                                            snackbarHostState.showSnackbar("Lỗi Cloudinary: Kiểm tra mạng hoặc cấu hình")
                                                        } else {
                                                            snackbarHostState.showSnackbar("Lỗi upload ảnh: $errorMsg")
                                                        }
                                                    }
                                                }
                                            }
                                        },

                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = PinkDark
                                        )
                                    ) {

                                        Text("Gửi")
                                    }
                                }

                                // PREVIEW IMAGE

                                if (selectedImages.isNotEmpty()) {

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        horizontalArrangement =
                                            Arrangement.spacedBy(8.dp)
                                    ) {

                                        selectedImages.forEach { uri ->

                                            AsyncImage(
                                                model = uri,
                                                contentDescription = null,

                                                modifier = Modifier
                                                    .size(55.dp)
                                                    .clip(
                                                        RoundedCornerShape(8.dp)
                                                    ),

                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // REVIEW LIST

                        reviews.forEach { review ->

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp)
                            ) {

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    if (review.userAvatar.isNotEmpty()) {

                                        val imageBytes = try {
                                            Base64.decode(review.userAvatar, Base64.DEFAULT)
                                        } catch (e: Exception) {
                                            null
                                        }

                                        val bitmap = imageBytes?.let {
                                            BitmapFactory.decodeByteArray(it, 0, it.size)
                                        }

                                        if (bitmap != null) {

                                            Image(
                                                bitmap = bitmap.asImageBitmap(),
                                                contentDescription = null,

                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .clip(CircleShape),

                                                contentScale = ContentScale.Crop
                                            )

                                        } else {

                                            Icon(
                                                Icons.Default.AccountCircle,
                                                contentDescription = null,
                                                modifier = Modifier.size(42.dp),
                                                tint = Color.LightGray
                                            )
                                        }

                                    } else {

                                        Icon(
                                            Icons.Default.AccountCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(42.dp),
                                            tint = Color.LightGray
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {

                                        Text(
                                            review.userName,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Row {

                                            repeat(5) { i ->

                                                Icon(
                                                    Icons.Default.Star,
                                                    null,

                                                    modifier = Modifier.size(14.dp),

                                                    tint =
                                                        if (i < review.rating.toInt())
                                                            Color(0xFFFFB800)
                                                        else
                                                            Color.LightGray
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        formatReviewTime(review.createdAt),
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    review.comment,
                                    modifier = Modifier.padding(start = 54.dp)
                                )

                                if (review.imageUrls.isNotEmpty()) {

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.padding(start = 54.dp),
                                        horizontalArrangement =
                                            Arrangement.spacedBy(8.dp)
                                    ) {

                                        review.imageUrls.forEach { imageUrl ->

                                            AsyncImage(
                                                model = imageUrl,
                                                contentDescription = null,

                                                modifier = Modifier
                                                    .size(80.dp)
                                                    .clip(
                                                        RoundedCornerShape(8.dp)
                                                    ),

                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Divider(color = Color(0xFFF1F1F1))
                            }
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        // BUTTONS

                        val cartController = remember {
                            CartController()
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            Button(
                                onClick = {

                                    if (
                                        prod.sizes.isNotEmpty() &&
                                        selectedSize == null
                                    ) {

                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                "Vui lòng chọn size"
                                            )
                                        }

                                        return@Button
                                    }

                                    if (
                                        prod.colors.isNotEmpty()
                                        && selectedColor == null
                                    ) {

                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                "Vui lòng chọn màu"
                                            )
                                        }

                                        return@Button
                                    }
                                    val finalSize = selectedSize ?: "none"
                                    val finalColor = selectedColor ?: "none"

                                    navController.navigate(
                                        "buy_now_checkout/${prod.id}/${
                                            Uri.encode(prod.name)
                                        }/${prod.price}/${
                                            Uri.encode(prod.images.firstOrNull() ?: "")
                                        }/$quantity/$finalSize/$finalColor/${
                                            Uri.encode(prod.brand)
                                        }"
                                    )
                                },

                                modifier = Modifier
                                    .weight(1f)
                                    .height(55.dp),

                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Black
                                )
                            ) {

                                Text(
                                    "Mua ngay",
                                    color = Color.White
                                )
                            }

                            Button(
                                onClick = {

                                    if (
                                        prod.sizes.isNotEmpty() &&
                                        selectedSize == null
                                    ) {

                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                "Vui lòng chọn size"
                                            )
                                        }

                                        return@Button
                                    }

                                    if (
                                        prod.colors.isNotEmpty()
                                        && selectedColor == null
                                    ) {

                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                "Vui lòng chọn màu"
                                            )
                                        }

                                        return@Button
                                    }

                                    cartController.addToCart(
                                        product = prod,

                                        quantity = quantity,

                                        size = selectedSize ?: "none",
                                        color = selectedColor ?: "none",

                                        onSuccess = {

                                            scope.launch {

                                                snackbarHostState.showSnackbar(
                                                    "Đã thêm vào giỏ hàng 🛍️"
                                                )

                                                delay(800)

                                                navController.navigate("main") {
                                                    popUpTo("main") {
                                                        inclusive = true
                                                    }
                                                }
                                            }
                                        }
                                    )
                                },

                                modifier = Modifier
                                    .weight(1f)
                                    .height(55.dp),

                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PinkDark
                                )
                            ) {

                                Icon(
                                    Icons.Default.ShoppingCart,
                                    null
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Text("Giỏ hàng")
                            }
                        }

                        Spacer(modifier = Modifier.height(30.dp))
                    }
                }
            }
        }
    } ?: Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        CircularProgressIndicator(color = PinkDark)
    }
}

fun formatReviewTime(time: Long): String {

    val sdf = SimpleDateFormat(
        "dd/MM/yyyy HH:mm",
        Locale.getDefault()
    )

    return sdf.format(Date(time))
}
