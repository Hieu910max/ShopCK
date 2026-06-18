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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.ck_fashionshopadmin.controller.OrderController
import com.example.ck_fashionshopadmin.model.CartItem
import com.example.ck_fashionshopadmin.client.service.PaymentResult
import com.example.ck_fashionshopadmin.client.service.VNPayHelper
import com.example.ck_fashionshopadmin.controller.UserController
import kotlinx.coroutines.launch
import android.util.Log
import com.example.ck_fashionshopadmin.controller.CouponController
import com.example.ck_fashionshopadmin.model.Coupon
//////////////////////////////////////////////////
// COLORS
//////////////////////////////////////////////////
val PrimaryPinkBuy = Color(0xFFFF6F91)
val SoftPinkBuy = Color(0xFFFFE4EC)
val BgPinkBuy = Color(0xFFFFF6F9)
val GrayBuy = Color(0xFF777777)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyNowCheckoutScreen(
    navController: NavController,
    cartItem: CartItem
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val orderController = remember { OrderController() }
    val userController = remember { UserController() }

    var address by remember { mutableStateOf("") }
    var voucherCode by remember { mutableStateOf("") }
    var shippingMethod by remember { mutableStateOf("delivery") }
    var paymentMethod by remember { mutableStateOf("COD") }
    var onlineMethod by remember { mutableStateOf("VNPay") }
    val couponController = remember {
        CouponController()
    }

    var coupons by remember {
        mutableStateOf<List<Coupon>>(emptyList())
    }

    var selectedCoupon by remember {
        mutableStateOf<Coupon?>(null)
    }
    LaunchedEffect(Unit) {
        val user = userController.getCurrentUser()
        user?.address?.let { address = it }
        couponController.loadCoupons { list ->

            coupons = list.filter {

                it.active &&
                        System.currentTimeMillis() < it.expiredAt
            }
        }
    }

    val shippingFee = if (shippingMethod == "delivery") 30000.0 else 0.0
    val subTotal =
        cartItem.productPrice * cartItem.quantity

    val discount =
        if (selectedCoupon != null) {

            subTotal *
                    selectedCoupon!!.discountPercent / 100

        } else 0.0

    val total =
        subTotal - discount + shippingFee
    val paymentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data
        if (uri != null) {
            when (val paymentResult = VNPayHelper.handlePaymentResult(uri)) {
                is PaymentResult.Success -> {

                    Toast.makeText(
                        context,
                        "Thanh toán thành công",
                        Toast.LENGTH_SHORT
                    ).show()

                    navController.navigate(
                        "payment_success?orderId=${paymentResult.orderId}"
                    ) {
                        popUpTo("main") {
                            inclusive = false
                        }
                    }
                }
                is PaymentResult.Failed -> {
                    scope.launch { snackbarHostState.showSnackbar("Thanh toán thất bại: ${paymentResult.message}") }
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = BgPinkBuy
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.background(Color.White, CircleShape)
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null, tint = PrimaryPinkBuy)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "Thanh toán", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    CheckoutCardBuy(title = "Địa chỉ nhận hàng") {
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Nhập địa chỉ giao hàng") },
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryPinkBuy,
                                unfocusedBorderColor = SoftPinkBuy,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            )
                        )
                    }
                }

                item {
                    CheckoutCardBuy(title = "Phương thức giao hàng") {
                        Column {
                            CheckoutOptionItem(title = "Giao hàng tận nơi", description = "Phí ship 30.000đ", selected = shippingMethod == "delivery") { shippingMethod = "delivery" }
                            Spacer(modifier = Modifier.height(10.dp))
                            CheckoutOptionItem(title = "Đến cửa hàng lấy", description = "Miễn phí", selected = shippingMethod == "pickup") { shippingMethod = "pickup" }
                        }
                    }
                }

                item {
                    CheckoutCardBuy(title = "Phương thức thanh toán") {
                        Column {
                            CheckoutOptionItem(title = "Thanh toán khi nhận hàng", description = "", selected = paymentMethod == "COD") { paymentMethod = "COD" }
                            Spacer(modifier = Modifier.height(10.dp))
                            CheckoutOptionItem(title = "Thanh toán Online", description = "VNPay / Momo / ZaloPay", selected = paymentMethod == "ONLINE") { paymentMethod = "ONLINE" }
                            if (paymentMethod == "ONLINE") {
                                Spacer(modifier = Modifier.height(14.dp))
                                OnlineMethodItem(name = "VNPay", selected = onlineMethod == "VNPay") { onlineMethod = "VNPay" }
                                OnlineMethodItem(name = "Momo", selected = onlineMethod == "Momo") { onlineMethod = "Momo" }
                                OnlineMethodItem(name = "ZaloPay", selected = onlineMethod == "ZaloPay") { onlineMethod = "ZaloPay" }
                            }
                        }
                    }
                }
                item {

                    CheckoutCardBuy(
                        title = "Voucher"
                    ) {

                        if (coupons.isEmpty()) {

                            Text(
                                text = "Không có voucher khả dụng",
                                color = GrayBuy
                            )

                        } else {

                            Column {

                                coupons.forEach { coupon ->

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {

                                                selectedCoupon = coupon
                                            }
                                            .background(
                                                if (selectedCoupon?.id == coupon.id)
                                                    SoftPinkBuy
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
                                                        PrimaryPinkBuy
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

                                            Text(
                                                text =
                                                    "Giảm ${coupon.discountPercent}%",

                                                color =
                                                    PrimaryPinkBuy,

                                                fontSize = 13.sp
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
                item {
                    Text(text = "Sản phẩm", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(modifier = Modifier.padding(14.dp)) {
                            AsyncImage(model = cartItem.productImage, contentDescription = null, modifier = Modifier.size(90.dp).clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.Crop)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = cartItem.productName, fontWeight = FontWeight.Bold, maxLines = 2)
                                Text(text = "Số lượng: ${cartItem.quantity}", color = GrayBuy, fontSize = 13.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "Size: ${cartItem.sizes}", color = GrayBuy, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(text = "Màu:", color = GrayBuy, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(
                                        try { Color(android.graphics.Color.parseColor(cartItem.colors)) } catch (e: Exception) { Color.Gray }
                                    ))
                                }
                            }
                            Text(text = "%,.0f đ".format(cartItem.productPrice * cartItem.quantity), color = PrimaryPinkBuy, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            SummaryRowBuy(title = "Tạm tính", value = "%,.0f đ".format(cartItem.productPrice * cartItem.quantity))
                            if (selectedCoupon != null) {

                                SummaryRowBuy(

                                    title =
                                        "Voucher (${selectedCoupon!!.discountPercent}%)",

                                    value =
                                        "-%,.0f đ".format(discount)
                                )
                            }
                            SummaryRowBuy(title = "Phí ship", value = "%,.0f đ".format(shippingFee))
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = SoftPinkBuy)
                            SummaryRowBuy(title = "Tổng cộng", value = "%,.0f đ".format(total), bold = true)
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            Button(
                onClick = {
                    if (address.isBlank()) {
                        scope.launch { snackbarHostState.showSnackbar("Vui lòng nhập địa chỉ nhận hàng") }
                        return@Button
                    }
                    scope.launch {
                        orderController.createOrder(
                            items = listOf(cartItem),
                            totalAmount = total,
                            shippingAddress = address,
                            paymentType = paymentMethod,
                            paymentGateway = if (paymentMethod == "ONLINE") onlineMethod else "",
                            onSuccess = { orderId ->
                                if (paymentMethod == "ONLINE") {

                                    val paymentUrl =
                                        VNPayHelper.createPaymentUrl(

                                            total,
                                            orderInfo =
                                                "Thanh toan don hang $orderId",
                                            orderId
                                        )

                                    Log.d("PAYMENT_URL", paymentUrl)

                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(paymentUrl)
                                    )
                                    Log.d("PAYMENT_FLOW", "ORDER ID: $orderId")
                                    Log.d("PAYMENT_FLOW", "PAYMENT URL: $paymentUrl")
                                    paymentLauncher.launch(intent)

                                } else {
                                    // Sửa lại lệnh navigate để khớp với AppNavigator (sử dụng query param)
                                    navController.navigate("payment_success?orderId=$orderId") {
                                        popUpTo("main") { inclusive = false }
                                    }
                                }
                            },
                            onError = { scope.launch { snackbarHostState.showSnackbar("Lỗi: $it") } }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(16.dp).height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPinkBuy)
            ) {
                Text(text = "Đặt hàng", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CheckoutCardBuy(title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun CheckoutOptionItem(title: String, description: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { onClick() }.background(if (selected) SoftPinkBuy else Color(0xFFF8F8F8)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick, colors = RadioButtonDefaults.colors(selectedColor = PrimaryPinkBuy))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(text = title, fontWeight = FontWeight.Bold)
            if (description.isNotEmpty()) { Text(text = description, color = GrayBuy, fontSize = 12.sp) }
        }
    }
}

@Composable
fun OnlineMethodItem(name: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(14.dp)).clickable { onClick() }.background(Color(0xFFF7F7F7)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick, colors = RadioButtonDefaults.colors(selectedColor = PrimaryPinkBuy))
        Spacer(modifier = Modifier.width(10.dp))
        Text(name, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SummaryRowBuy(title: String, value: String, bold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = title, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(text = value, color = PrimaryPinkBuy, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
    }
}
