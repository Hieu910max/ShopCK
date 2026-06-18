package com.example.ck_fashionshopadmin.client.views

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.ck_fashionshopadmin.controller.CartController
import com.example.ck_fashionshopadmin.controller.OrderController
import com.example.ck_fashionshopadmin.controller.UserController
import com.example.ck_fashionshopadmin.model.CartItem
import com.example.ck_fashionshopadmin.client.service.PaymentResult
import com.example.ck_fashionshopadmin.client.service.VNPayHelper
import kotlinx.coroutines.launch
import com.example.ck_fashionshopadmin.controller.CouponController
import com.example.ck_fashionshopadmin.model.Coupon
// ================= COLORS =================

val PrimaryPink4 = Color(0xFFFF6F91)
val SoftPink4 = Color(0xFFFFE4EC)
val BackgroundPink = Color(0xFFFFF6F9)
val GrayText = Color(0xFF777777)

@Composable
fun CheckoutScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    cartController: CartController,
    navController: NavController
) {

    val cartItems =
        cartController.selectedCartItems.collectAsState().value

    var cartTotal by remember {
        mutableStateOf(0.0)
    }

    var userAddress by remember {
        mutableStateOf("")
    }

    var voucherCode by remember {
        mutableStateOf("")
    }

    var shippingMethod by remember {
        mutableStateOf("delivery")
    }

    var paymentMethod by remember {
        mutableStateOf("COD")
    }

    var onlineMethod by remember {
        mutableStateOf("VNPay")
    }
    val couponController = remember {
        CouponController()
    }

    var coupons by remember {
        mutableStateOf<List<Coupon>>(emptyList())
    }

    var selectedCoupon by remember {
        mutableStateOf<Coupon?>(null)
    }
    val userController = remember {
        UserController()
    }
    LaunchedEffect(Unit) {

        val user = userController.getCurrentUser()

        user?.address?.let {
            userAddress = it
        }
        couponController.loadCoupons { list ->

            coupons = list.filter {

                it.active &&
                        System.currentTimeMillis() < it.expiredAt
            }
        }
    }
    LaunchedEffect(
        cartItems,
        shippingMethod,
        selectedCoupon
    ) {

        val subtotal = cartItems.sumOf {

            it.productPrice * it.quantity
        }

        val shippingFee =
            if (shippingMethod == "delivery")
                30000.0
            else
                0.0

        val discount =
            if (selectedCoupon != null) {

                subtotal *
                        selectedCoupon!!.discountPercent / 100

            } else 0.0

        cartTotal =
            subtotal - discount + shippingFee
    }



    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPink)
    ) {

        // ================= HEADER =================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 14.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .background(Color.White, CircleShape)
            ) {

                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = null,
                    tint = PrimaryPink4
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Checkout",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {

            // ================= ADDRESS =================

            item {

                CheckoutCard(title = "Địa chỉ nhận hàng") {

                    OutlinedTextField(
                        value = userAddress,
                        onValueChange = {
                            userAddress = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Nhập địa chỉ giao hàng")
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPink4,
                            unfocusedBorderColor = SoftPink4,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )
                }
            }

            // ================= VOUCHER =================

            item {

                CheckoutCard(
                    title = "Voucher của Shop"
                ) {

                    if (coupons.isEmpty()) {

                        Text(
                            text = "Không có voucher khả dụng",
                            color = GrayText
                        )

                    } else {

                        Column {

                            coupons.forEach { coupon ->

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {

                                            selectedCoupon = coupon
                                        }
                                        .background(
                                            if (
                                                selectedCoupon?.id ==
                                                coupon.id
                                            )
                                                SoftPink4
                                            else
                                                Color(0xFFF8F8F8)
                                        )
                                        .padding(14.dp),

                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    RadioButton(

                                        selected =
                                            selectedCoupon?.id ==
                                                    coupon.id,

                                        onClick = {

                                            selectedCoupon = coupon
                                        },

                                        colors =
                                            RadioButtonDefaults.colors(
                                                selectedColor =
                                                    PrimaryPink4
                                            )
                                    )

                                    Spacer(
                                        modifier = Modifier.width(10.dp)
                                    )

                                    Column {

                                        Text(
                                            text = coupon.title,
                                            fontWeight =
                                                FontWeight.Bold
                                        )

                                        Spacer(
                                            modifier = Modifier.height(4.dp)
                                        )

                                        Text(
                                            text =
                                                "Giảm ${coupon.discountPercent}%",

                                            color = PrimaryPink4
                                        )
                                    }
                                }

                                Spacer(
                                    modifier = Modifier.height(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ================= SHIPPING =================

            item {

                CheckoutCard(title = "Phương thức vận chuyển") {

                    Column {

                        ShippingItem(
                            title = "Giao hàng tận nơi",
                            description = "Phí ship 30.000đ",
                            selected = shippingMethod == "delivery"
                        ) {
                            shippingMethod = "delivery"
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        ShippingItem(
                            title = "Đến cửa hàng lấy",
                            description = "Miễn phí",
                            selected = shippingMethod == "pickup"
                        ) {
                            shippingMethod = "pickup"
                        }
                    }
                }
            }

            // ================= PAYMENT =================

            item {

                CheckoutCard(title = "Phương thức thanh toán") {

                    Column {

                        PaymentItem(
                            title = "Thanh toán khi nhận hàng",
                            selected = paymentMethod == "COD"
                        ) {
                            paymentMethod = "COD"
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        PaymentItem(
                            title = "Thanh toán Online",
                            selected = paymentMethod == "ONLINE"
                        ) {
                            paymentMethod = "ONLINE"
                        }

                        if (paymentMethod == "ONLINE") {

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Chọn cổng thanh toán",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OnlinePaymentMethod(
                                name = "VNPay",
                                selected = onlineMethod == "VNPay"
                            ) {
                                onlineMethod = "VNPay"
                            }

                            OnlinePaymentMethod(
                                name = "Momo",
                                selected = onlineMethod == "Momo"
                            ) {
                                onlineMethod = "Momo"
                            }

                            OnlinePaymentMethod(
                                name = "ZaloPay",
                                selected = onlineMethod == "ZaloPay"
                            ) {
                                onlineMethod = "ZaloPay"
                            }
                        }
                    }
                }
            }

            // ================= PRODUCTS =================

            item {

                Text(
                    text = "Sản phẩm",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }

            items(cartItems) { item ->


                ProductItem(item)
            }

            // ================= SUMMARY =================

            item {

                SummarySection(

                    subtotal = cartItems.sumOf {
                        it.productPrice * it.quantity
                    },

                    shippingFee =
                        if (shippingMethod == "delivery")
                            30000.0
                        else
                            0.0,

                    discount =
                        if (selectedCoupon != null)
                            cartItems.sumOf {
                                it.productPrice * it.quantity
                            } *
                                    selectedCoupon!!.discountPercent / 100
                        else
                            0.0,

                    total = cartTotal
                )
            }
        }

        // ================= BUTTON =================

        PlaceOrderButton(

            cartController = cartController,
            orderController = OrderController(),
            userAddress = userAddress,
            paymentType = paymentMethod,
            paymentGateway = onlineMethod,
            total = cartTotal,
            navController = navController
        )
    }
}

//////////////////////////////////////////////////
// CARD
//////////////////////////////////////////////////

@Composable
fun CheckoutCard(
    title: String,
    content: @Composable () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            content()
        }
    }
}

//////////////////////////////////////////////////
// SHIPPING ITEM
//////////////////////////////////////////////////

@Composable
fun ShippingItem(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable {
                onClick()
            }
            .background(
                if (selected)
                    SoftPink4
                else
                    Color(0xFFF8F8F8)
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = PrimaryPink4
            )
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column {

            Text(
                text = title,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = description,
                color = GrayText
            )
        }
    }
}

//////////////////////////////////////////////////
// PAYMENT ITEM
//////////////////////////////////////////////////

@Composable
fun PaymentItem(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable {
                onClick()
            }
            .background(
                if (selected)
                    SoftPink4
                else
                    Color(0xFFF8F8F8)
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = PrimaryPink4
            )
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = title,
            fontWeight = FontWeight.Medium
        )
    }
}

//////////////////////////////////////////////////
// ONLINE PAYMENT
//////////////////////////////////////////////////

@Composable
fun OnlinePaymentMethod(
    name: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable {
                onClick()
            }
            .background(Color(0xFFF7F7F7))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = PrimaryPink4
            )
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(name)
    }
}

//////////////////////////////////////////////////
// PRODUCT ITEM
//////////////////////////////////////////////////

@Composable
fun ProductItem(
    cartItem: CartItem
){

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Row(
            modifier = Modifier.padding(12.dp),
        ){


            AsyncImage(
                model = cartItem.productImage,
                contentDescription = null,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    cartItem.productName,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    "Số lượng: ${cartItem.quantity}",
                    color = GrayText
                )
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    "Size: ${cartItem.sizes}",
                    color = GrayText
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        "Màu:",
                        color = GrayText
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(
                                try {
                                    Color(android.graphics.Color.parseColor(cartItem.colors))
                                } catch (e: Exception) {
                                    Color.Gray
                                }
                            )
                    )
                }
            }

            Text(
                text = "%,.0f đ".format(
                    cartItem.productPrice *
                            cartItem.quantity
                ),
                color = PrimaryPink4,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

//////////////////////////////////////////////////
// SUMMARY
//////////////////////////////////////////////////

@Composable
fun SummarySection(
    subtotal: Double,
    shippingFee: Double,
    discount: Double,
    total: Double
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            if (discount > 0) {

                Spacer(modifier = Modifier.height(8.dp))

                SummaryRow(
                    "Giảm giá",
                    "-%,.0f đ".format(discount)
                )
            }
            SummaryRow(
                "Tạm tính",
                "%,.0f đ".format(subtotal)
            )

            Spacer(modifier = Modifier.height(8.dp))

            SummaryRow(
                "Phí ship",
                "%,.0f đ".format(shippingFee)
            )

            Divider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = SoftPink4
            )

            SummaryRow(
                "Tổng cộng",
                "%,.0f đ".format(total),
                true
            )
        }
    }
}

@Composable
fun SummaryRow(
    title: String,
    value: String,
    bold: Boolean = false
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            text = title,
            fontWeight =
                if (bold)
                    FontWeight.Bold
                else
                    FontWeight.Normal
        )

        Text(
            text = value,
            color = PrimaryPink4,
            fontWeight =
                if (bold)
                    FontWeight.Bold
                else
                    FontWeight.Normal
        )
    }
}

//////////////////////////////////////////////////
// PLACE ORDER BUTTON
//////////////////////////////////////////////////

@Composable
fun PlaceOrderButton(

    cartController: CartController,
    orderController: OrderController,
    userAddress: String,
    paymentType: String,        // COD / ONLINE
    paymentGateway: String,
    total: Double,
    navController: NavController,
    isBuyNow: Boolean = false
) {

    val context = LocalContext.current
    val cartItems =
        cartController.selectedCartItems.collectAsState().value
    val scope = rememberCoroutineScope()
    val paymentLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
        ) { result ->

            val uri =
                result.data?.data
                    ?: result.data?.getStringExtra("data")?.let {
                        Uri.parse(it)
                    }

            if (uri != null) {

                when (
                    val paymentResult =
                        VNPayHelper.handlePaymentResult(uri)
                ) {

                    is PaymentResult.Success -> {

                        Toast.makeText(
                            context,
                            "Thanh toán thành công",
                            Toast.LENGTH_SHORT
                        ).show()

                        if (!isBuyNow) {
                            cartItems.forEach {
                                cartController.removeCartItem(it.id)
                            }
                        }

                        navController.navigate(
                            "payment_success?orderId=${paymentResult.orderId}"
                        ) {
                            popUpTo("main") {
                                inclusive = false
                            }
                        }
                    }

                    is PaymentResult.Failed -> {

                        Toast.makeText(
                            context,
                            paymentResult.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    var isLoading by remember {
        mutableStateOf(false)
    }

    // Lưu orderId để update sau khi thanh toán
    var currentOrderId by remember {
        mutableStateOf("")
    }



    Button(

        onClick = {

            if (userAddress.isEmpty()) {

                Toast.makeText(
                    context,
                    "Vui lòng nhập địa chỉ",
                    Toast.LENGTH_SHORT
                ).show()

                return@Button
            }
            if (paymentType == "ONLINE" && paymentGateway.isEmpty()) {
                Toast.makeText(context, "Vui lòng chọn cổng thanh toán", Toast.LENGTH_SHORT).show()
                return@Button
            }

            scope.launch {

                isLoading = true

                try {

                    ////////////////// COD //////////////////

                    if (paymentType  == "COD") {

                        orderController.createOrder(
                            items = cartItems,
                            totalAmount = total,
                            shippingAddress = userAddress,

                            paymentType = "COD",
                            paymentGateway = "",

                            onSuccess = { orderId ->

                                if (!isBuyNow) {
                                    cartItems.forEach {
                                        cartController.removeCartItem(it.id)
                                    }
                                }
                                // FIX: TRUYỀN ID SANG MÀN HÌNH THÀNH CÔNG
                                navController.navigate("payment_success?orderId=$orderId") {
                                    popUpTo("main") { inclusive = false }
                                }
                            },

                            onError = {

                                Toast.makeText(
                                    context,
                                    it,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )

                    } else {

                        ////////////////// ONLINE //////////////////

                        orderController.createOrder(
                            items = cartItems,
                            totalAmount = total,
                            shippingAddress = userAddress,

                            paymentType = "ONLINE",
                            paymentGateway = paymentGateway,

                            onSuccess = { orderId ->

                                currentOrderId = orderId

                                val paymentUrl =
                                    VNPayHelper.createPaymentUrl(
                                        amount = total,
                                        orderInfo =
                                            "Thanh toan don hang $orderId",
                                        orderId = orderId
                                    )

                                val intent =
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(paymentUrl)
                                    )

                                paymentLauncher.launch(intent)
                            },

                            onError = {

                                Toast.makeText(
                                    context,
                                    it,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }

                } finally {

                    isLoading = false
                }
            }
        },

        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(58.dp),

        shape = RoundedCornerShape(18.dp),

        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryPink4
        )
    ) {

        if (isLoading) {

            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.size(22.dp)
            )

        } else {

            Text(
                text = "Đặt hàng",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}