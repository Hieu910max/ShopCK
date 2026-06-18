package com.example.ck_fashionshopadmin.view.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.LocalActivity
import com.example.ck_fashionshopadmin.controller.CouponController
import com.example.ck_fashionshopadmin.model.Coupon
import com.example.ck_fashionshopadmin.view.components.CouponCard
import com.example.ck_fashionshopadmin.view.components.AddCouponDialog
class PromotionActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            PromotionScreen()
        }
    }
}

@Composable
fun PromotionScreen() {

    val activity =
        LocalActivity.current

    val controller =
        CouponController()

    var coupons by remember {

        mutableStateOf<List<Coupon>>(emptyList())
    }
    var showDialog by remember {

        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {

        controller.loadCoupons {

            coupons = it
        }
    }

    Scaffold(

        floatingActionButton = {

            FloatingActionButton(

                onClick = {

                    showDialog = true
                },

                containerColor =
                    Color(0xFF7E57C2)
            ) {

                Text("+")
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F8F8))
        ) {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(16.dp)
            ) {

                item {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        IconButton(
                            onClick = {
                                activity?.finish()
                            }
                        ) {

                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = null
                            )
                        }

                        Spacer(
                            modifier = Modifier.width(8.dp)
                        )

                        Text(
                            text = "Khuyến mãi",

                            fontSize = 24.sp,

                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                items(coupons) { coupon ->

                    CouponCard(

                        coupon = coupon,

                        onToggle = {

                            controller.updateCouponStatus(

                                coupon.id,
                                it
                            )

                            controller.loadCoupons {

                                coupons = it
                            }
                        },

                        onDelete = {

                            controller.deleteCoupon(

                                coupon.id
                            ) {

                                controller.loadCoupons {

                                    coupons = it
                                }
                            }
                        }
                    )
                }
            }
            if (showDialog) {

                AddCouponDialog(

                    onDismiss = {

                        showDialog = false
                    },

                    onAdd = { title, percent, expiredAt ->

                        controller.addCoupon(

                            title = title,

                            discountPercent = percent,

                            expiredAt = expiredAt,

                            onSuccess = {

                                controller.loadCoupons {

                                    coupons = it
                                }

                                showDialog = false
                            }
                        )
                    }
                )
            }
        }
    }
}