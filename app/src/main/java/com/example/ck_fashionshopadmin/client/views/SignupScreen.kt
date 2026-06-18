package com.example.ck_fashionshopadmin.client.views



import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip

import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.navigation.NavController

import kotlinx.coroutines.*

import com.example.ck_fashionshopadmin.R
import com.example.ck_fashionshopadmin.controller.AuthController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(
    navController: NavController,
    authController: AuthController
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var signupError by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val mainColor = Color(0xFFD81B60)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBFC)) // 🌸 nền hồng nhẹ
            .pointerInput(Unit) {
                detectTapGestures { focusManager.clearFocus() }
            },
        contentAlignment = Alignment.Center
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(40.dp))

            // 🌸 ẢNH
            Image(
                painter = painterResource(id = R.drawable.thuonghieu),
                contentDescription = null,
                modifier = Modifier
                    .size(160.dp)
                    .clip(RoundedCornerShape(24.dp))
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 🌸 TITLE
            Text(
                text = "Tạo tài khoản",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = mainColor
            )

            Text(
                text = "Bắt đầu hành trình mua sắm 💖",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 🌸 FORM
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    // EMAIL
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            signupError = false
                        },
                        label = { Text("Email") },
                        leadingIcon = {
                            Icon(Icons.Default.Email, null, tint = mainColor)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = mainColor,
                            unfocusedBorderColor = Color(0xFFE0E0E0)
                        )
                    )

                    // PASSWORD
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            signupError = false
                        },
                        label = { Text("Mật khẩu") },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, null, tint = mainColor)
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = mainColor,
                            unfocusedBorderColor = Color(0xFFE0E0E0)
                        )
                    )

                    // CONFIRM PASSWORD
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            signupError = false
                        },
                        label = { Text("Nhập lại mật khẩu") },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, null, tint = mainColor)
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = mainColor,
                            unfocusedBorderColor = Color(0xFFE0E0E0)
                        )
                    )

                    // ❌ ERROR
                    if (signupError) {
                        Text(
                            text = "Email đã tồn tại hoặc mật khẩu không khớp",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }

                    // 🔥 BUTTON
                    val scope = rememberCoroutineScope()

                    Button(
                        onClick = {
                            println("CLICK REGISTER") // 🔥 debug

                            signupError = false

                            if (password != confirmPassword ||
                                email.isBlank() ||
                                password.isBlank()
                            ) {
                                signupError = true
                                return@Button
                            }

                            scope.launch {
                                val success = authController.register(email, password)

                                if (success) {
                                    println("REGISTER SUCCESS")

                                    navController.navigate("login") {
                                        popUpTo("signup") { inclusive = true }
                                    }
                                } else {
                                    println("REGISTER FAIL")
                                    signupError = true
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = mainColor)
                    ) {
                        Text("Đăng ký", fontWeight = FontWeight.Medium)
                    }

                    // 🌸 LINK LOGIN
                    TextButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            "Đã có tài khoản? Đăng nhập",
                            color = mainColor
                        )
                    }
                }
            }
        }
    }
}