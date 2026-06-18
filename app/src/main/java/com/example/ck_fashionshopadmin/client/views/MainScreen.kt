@file:OptIn(ExperimentalFoundationApi::class)
package com.example.ck_fashionshopadmin.client.views
import android.util.Log
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.ck_fashionshopadmin.controller.CartController
import com.example.ck_fashionshopadmin.controller.FavoriteController
import com.example.ck_fashionshopadmin.controller.ReviewController
import com.example.ck_fashionshopadmin.model.Favorite
import com.example.ck_fashionshopadmin.model.LoaiSp
import com.example.ck_fashionshopadmin.model.Product
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import androidx.compose.foundation.ExperimentalFoundationApi
import com.example.ck_fashionshopadmin.client.components.BlogSection

// ================= COLOR =================
val PrimaryPink = Color(0xFFFF6F91)
val Background = Color(0xFFFFF6F9)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainScreen(navController: NavController) {

    val cartController = remember { CartController() }
    val gridState = rememberLazyGridState()

    var search by remember { mutableStateOf("") }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var categories by remember { mutableStateOf<List<LoaiSp>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }

    var sortByPrice by remember { mutableStateOf<String?>(null) }
    var minRating by remember { mutableStateOf(0) }

    var currentPage by remember { mutableStateOf(1) }
    val pageSize = 6

    LaunchedEffect(Unit) {
        val db = FirebaseFirestore.getInstance()
        
        db.collection("products").addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            if (snapshot != null) {
                products = snapshot.documents.mapNotNull { it.toObject(Product::class.java) }
                isLoading = false
            }
        }

        db.collection("loaisanpham").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                categories = snapshot.documents.mapNotNull { it.toObject(LoaiSp::class.java) }
            }
        }
    }

    val filteredProducts = products.filter { product ->
        val matchCategory = selectedCategoryId == null || product.loai == selectedCategoryId
        val matchSearch = product.name.contains(search, ignoreCase = true)
        val matchRating = product.rating >= minRating
        matchCategory && matchSearch && matchRating
    }.let { list ->
        when (sortByPrice) {
            "asc" -> list.sortedBy { it.price }
            "desc" -> list.sortedByDescending { it.price }
            else -> list
        }
    }

    LaunchedEffect(search, selectedCategoryId, sortByPrice, minRating) {
        currentPage = 1
    }

    val totalPages = remember(filteredProducts) {
        val pages = Math.ceil(filteredProducts.size.toDouble() / pageSize).toInt()
        if (pages < 1) 1 else pages
    }

    val paginatedProducts = remember(filteredProducts, currentPage) {
        val start = (currentPage - 1) * pageSize
        filteredProducts.drop(start).take(pageSize)
    }

    Scaffold(
        bottomBar = { BottomBar(navController) },
        containerColor = Background
    ) { padding ->

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryPink)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Header(navController, cartController)

                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(span = { GridItemSpan(2) }) {
                        SearchBar(search) { search = it }
                    }

                    item(span = { GridItemSpan(2) }) {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item {
                                Icon(Icons.Default.FilterList, contentDescription = null, tint = PrimaryPink, modifier = Modifier.padding(start = 8.dp))
                            }
                            item {
                                FilterChip(
                                    selected = sortByPrice == "asc",
                                    onClick = { sortByPrice = if (sortByPrice == "asc") null else "asc" },
                                    label = { Text("Giá thấp -> Cao") },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryPink, selectedLabelColor = Color.White)
                                )
                            }
                            item {
                                FilterChip(
                                    selected = sortByPrice == "desc",
                                    onClick = { sortByPrice = if (sortByPrice == "desc") null else "desc" },
                                    label = { Text("Giá cao -> Thấp") },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryPink, selectedLabelColor = Color.White)
                                )
                            }
                            items(listOf(5, 4, 3)) { rating ->
                                FilterChip(
                                    selected = minRating == rating,
                                    onClick = { minRating = if (minRating == rating) 0 else rating },
                                    label = { Text("$rating ⭐ trở lên") },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryPink, selectedLabelColor = Color.White)
                                )
                            }
                        }
                    }

                    item(span = { GridItemSpan(2) }) { Banner() }

                    item(span = { GridItemSpan(2) }) {
                        SectionTitle("Danh mục")
                    }

                    item(span = { GridItemSpan(2) }) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp)
                        ) {
                            items(categories) { category ->
                                ItemCategory(
                                    loai = category,
                                    isSelected = selectedCategoryId == category.id,
                                    onClick = {
                                        selectedCategoryId = if (selectedCategoryId == category.id) null else category.id
                                    }
                                )
                            }
                        }
                    }

                    item(span = { GridItemSpan(2) }) {
                        Spacer(modifier = Modifier.height(16.dp))
                        SectionTitle("Sản phẩm (${filteredProducts.size})")
                    }

                    if (paginatedProducts.isEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                                Text("Không tìm thấy sản phẩm phù hợp", color = Color.Gray)
                            }
                        }
                    } else {
                        items(paginatedProducts) { product ->
                            ProductItem(product = product, navController = navController)
                        }
                    }

                    item(span = { GridItemSpan(2) }) {
                        PaginationControls(
                            currentPage = currentPage,
                            totalPages = totalPages,
                            onPageChange = { currentPage = it }
                        )
                    }

                    item(span = { GridItemSpan(2) }) {
                        BlogSection()
                    }
                }
            }
        }
    }
}

@Composable
fun ProductItem(product: Product, navController: NavController) {
    val favoriteController = remember { FavoriteController() }
    val reviewController = remember { ReviewController() } // 🔥 Thêm controller để lấy review
    
    var liked by remember { mutableStateOf(false) }
    // 🔥 Biến trạng thái để lưu số sao thực tế tính từ bình luận
    var realRating by remember { mutableDoubleStateOf(product.rating) }

    LaunchedEffect(product.id) { 
        favoriteController.isFavorite(product.id) { liked = it } 
        
        // 🔥 Lấy review thực tế để tính toán lại rating, tránh hiển thị 0.0
        reviewController.getReviews(product.id) { reviews ->
            if (reviews.isNotEmpty()) {
                realRating = reviews.map { it.rating }.average()
            }
        }
    }
    
    val image = product.images.firstOrNull().orEmpty()

    Card(
        modifier = Modifier.fillMaxWidth().clickable { navController.navigate("product_detail/${product.id}") },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column {
            Box {
                AsyncImage(model = image, contentDescription = null, modifier = Modifier.fillMaxWidth().height(160.dp), contentScale = ContentScale.Crop)
                IconButton(
                    onClick = {
                        liked = !liked
                        if (liked) {
                            favoriteController.addFavorite(Favorite(userId = FirebaseAuth.getInstance().currentUser?.uid ?: "", productId = product.id, productName = product.name, productPrice = product.price, productImage = image))
                        } else {
                            favoriteController.removeFavorite(product.id)
                        }
                    },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(imageVector = if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = null, tint = if (liked) Color.Red else Color.White)
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(product.name, fontWeight = FontWeight.Bold, maxLines = 1)
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, Modifier.size(14.dp), Color(0xFFFFB800))
                    // 🔥 Hiển thị realRating (tính từ review) thay vì product.rating (từ bảng products)
                    Text(text = " %.1f".format(realRating), fontSize = 12.sp, color = Color.Gray)
                }
                
                Text("%,.0f đ".format(product.price), color = PrimaryPink, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ... Giữ nguyên các Composable khác ...
@Composable
fun PaginationControls(currentPage: Int, totalPages: Int, onPageChange: (Int) -> Unit) {
    if (totalPages <= 1) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { if (currentPage > 1) onPageChange(currentPage - 1) },
            enabled = currentPage > 1
        ) {
            Icon(Icons.Default.KeyboardArrowLeft, contentDescription = null, tint = if (currentPage > 1) PrimaryPink else Color.Gray)
        }

        for (i in 1..totalPages) {
            val isSelected = i == currentPage
            TextButton(
                onClick = { onPageChange(i) },
                modifier = Modifier.size(38.dp),
                shape = CircleShape,
                colors = ButtonDefaults.textButtonColors(
                    containerColor = if (isSelected) PrimaryPink else Color.Transparent,
                    contentColor = if (isSelected) Color.White else Color.Black
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(text = i.toString(), fontWeight = if(isSelected) FontWeight.Bold else FontWeight.Normal)
            }
            if (i < totalPages) Spacer(modifier = Modifier.width(4.dp))
        }

        IconButton(
            onClick = { if (currentPage < totalPages) onPageChange(currentPage + 1) },
            enabled = currentPage < totalPages
        ) {
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = if (currentPage < totalPages) PrimaryPink else Color.Gray)
        }
    }
}

@Composable
fun Header(navController: NavController, cartController: CartController) {
    val cartItems by cartController.cartItems.collectAsState()
    LaunchedEffect(Unit) { cartController.listenToUserCart() }
    val totalItems = cartItems.sumOf { it.quantity }

    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = "https://cdn-icons-png.flaticon.com/512/6997/6997662.png",
            contentDescription = null,
            modifier = Modifier.size(45.dp).clip(CircleShape)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Fashion Shop", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text("Welcome back 💖", fontSize = 12.sp, color = Color.Gray)
        }
        IconButton(onClick = { navController.navigate("cart") }) {
            Box {
                Icon(Icons.Default.ShoppingCart, contentDescription = null)
                if (totalItems > 0) {
                    Box(
                        modifier = Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-6).dp).size(18.dp).background(Color.Red, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(totalItems.toString(), color = Color.White, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBar(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text("Search...") },
        leadingIcon = { Icon(Icons.Default.Search, null) },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPink)
    )
}

@Composable
fun Banner() {
    val images = listOf(
        "https://myimg.org/ib/pL3JiC8igIlApJq_1773462043.jpg",
        "https://myimg.org/ib/5saZGoBlV3m08Lz_1773462131.jpg",
        "https://myimg.org/ib/EuDIuJbMxtcOXoU_1773462169.jpg"
    )
    val pager = rememberPagerState(pageCount = { images.size })
    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            pager.animateScrollToPage((pager.currentPage + 1) % images.size)
        }
    }
    HorizontalPager(state = pager, modifier = Modifier.height(160.dp)) {
        AsyncImage(
            model = images[it],
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(20.dp)),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun ItemCategory(loai: LoaiSp, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.size(width = 100.dp, height = 110.dp).padding(vertical = 4.dp).clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            if (!loai.images.isNullOrEmpty()) {
                AsyncImage(model = loai.images, contentDescription = null, modifier = Modifier.size(42.dp).padding(bottom = 8.dp), contentScale = ContentScale.Fit)
            }
            Text(text = loai.name, color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(text = title, modifier = Modifier.padding(start = 20.dp, top = 10.dp), fontWeight = FontWeight.Bold, fontSize = 18.sp)
}

@Composable
fun BottomBar(navController: NavController) {
    NavigationBar {
        val routes = listOf("main", "favorite", "history", "profile")
        val icons = listOf(Icons.Outlined.Home, Icons.Outlined.FavoriteBorder, Icons.Outlined.History, Icons.Outlined.PersonOutline)
        routes.forEachIndexed { index, route ->
            NavigationBarItem(selected = false, onClick = { navController.navigate(route) }, icon = { Icon(icons[index], contentDescription = route) })
        }
    }
}
