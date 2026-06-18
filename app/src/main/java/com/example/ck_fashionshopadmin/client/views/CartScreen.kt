package com.example.ck_fashionshopadmin.client.views



import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.ck_fashionshopadmin.controller.CartController
import com.example.ck_fashionshopadmin.model.CartItem
import kotlinx.coroutines.launch

// ===== PINK THEME =====
val PrimaryPink3 = Color(0xFFFF8FAB)
val SoftPink3 = Color(0xFFFFE4EC)
val BgPink = Color(0xFFFFF6F9)
val TextGray3 = Color(0xFF777777)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    navController: NavController,
    cartController: CartController
) {
    val cartItems = cartController.cartItems.collectAsState().value
    val cartTotal = remember { mutableStateOf(0.0) }

    // Lưu id của bản ghi giỏ hàng
    val selectedItems = remember {
        mutableStateListOf<String>()
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { cartController.listenToUserCart() }

    LaunchedEffect(cartItems, selectedItems.toList()) {
        cartTotal.value = cartItems
            .filter {
                selectedItems.contains(it.id)
            }
            .sumOf {
                it.productPrice * it.quantity
            }
    }

    Scaffold(
        containerColor = BgPink,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = BgPink
                ),
                title = {
                    Text("My Cart", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.navigateUp() },
                        modifier = Modifier
                            .padding(8.dp)
                            .background(Color.White, CircleShape)
                            .size(40.dp)
                    ) {
                        Icon(Icons.Default.KeyboardArrowLeft, "Back")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            if (cartItems.isEmpty()) {
                EmptyCartMessage(navController)
            } else {
                // --- Dòng Chọn tất cả ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isAllSelected = cartItems.isNotEmpty() && selectedItems.size == cartItems.size

                    Checkbox(
                        checked = isAllSelected,
                        onCheckedChange = { isChecked ->
                            selectedItems.clear()
                            if (isChecked) {
                                selectedItems.addAll(cartItems.map { it.id })
                            }
                        },
                        colors = CheckboxDefaults.colors(checkedColor = PrimaryPink3)
                    )
                    Text(
                        text = "Chọn tất cả (${cartItems.size})",
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        color = Color.Black
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(cartItems) { item ->
                        CartItemCard(
                            cartItem = item,
                            checked = selectedItems.contains(item.id),
                            onCheckedChange = { isChecked ->
                                if (isChecked) {
                                    if (!selectedItems.contains(item.id)) {
                                        selectedItems.add(item.id)
                                    }
                                } else {
                                    selectedItems.remove(item.id)
                                }
                            },
                            onQuantityChange = {
                                cartController.updateCartItemQuantity(item.id, it)
                            },
                            onRemove = {
                                cartController.removeCartItem(item.id)
                            }
                        )
                    }
                }

                CartSummary(cartTotal.value) {
                    if (selectedItems.isEmpty()) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Vui lòng chọn ít nhất một sản phẩm để thanh toán")
                        }
                        return@CartSummary
                    }

                    val selectedCartList = cartItems.filter {
                        selectedItems.contains(it.id)
                    }

                    cartController.setSelectedCartItems(selectedCartList)
                    navController.navigate("checkout")
                }
            }
        }
    }
}

@Composable
fun CartItemCard(
    cartItem: CartItem,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(checkedColor = PrimaryPink3)
            )

            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(SoftPink3),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = cartItem.productImage,
                    contentDescription = null,
                    modifier = Modifier.size(70.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        cartItem.productName,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        fontSize = 16.sp
                    )

                    IconButton(onClick = onRemove) {
                        Icon(Icons.Default.Delete, null, tint = PrimaryPink3)
                    }
                }

                Text(cartItem.productBrand, color = TextGray3, fontSize = 13.sp)
                Row {
                    Text(text = "Size: ${cartItem.sizes}", color = TextGray3, fontSize = 13.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = "Color: ${cartItem.colors}", color = TextGray3, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "%,.0f đ".format(cartItem.productPrice),
                        color = PrimaryPink3,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SoftPink3)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (cartItem.quantity > 1) onQuantityChange(cartItem.quantity - 1) }) {
                            Icon(Icons.Default.Remove, null)
                        }
                        Text(cartItem.quantity.toString(), fontWeight = FontWeight.Bold)
                        IconButton(onClick = { onQuantityChange(cartItem.quantity + 1) }) {
                            Icon(Icons.Default.Add, null)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CartSummary(
    cartTotal: Double,
    onCheckoutClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 35.dp, topEnd = 35.dp),
        color = Color.White,
        shadowElevation = 20.dp
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            TextField(
                value = "",
                onValueChange = {},
                placeholder = { Text("Discount code", color = TextGray3) },
                modifier = Modifier.fillMaxWidth().height(55.dp),
                shape = RoundedCornerShape(15.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = SoftPink3,
                    unfocusedContainerColor = SoftPink3,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                trailingIcon = {
                    Text("Apply", color = PrimaryPink3, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 16.dp))
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("Subtotal", color = TextGray3)
                Text("%,.0f đ".format(cartTotal), fontWeight = FontWeight.Bold)
            }

            Divider(Modifier.padding(vertical = 12.dp), color = SoftPink3)

            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("Total", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("%,.0f đ".format(cartTotal), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = PrimaryPink3)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onCheckoutClick,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink3)
            ) {
                Text("Checkout", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun EmptyCartMessage(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.ShoppingCart, null, tint = Color(0xFFFF6F91), modifier = Modifier.size(80.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Giỏ hàng trống", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Hãy thêm sản phẩm vào giỏ hàng", color = Color.Gray)
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                navController.navigate("main") { popUpTo("cart") { inclusive = true } }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6F91)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text("Mua sắm ngay")
        }
    }
}
