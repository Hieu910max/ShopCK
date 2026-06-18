package com.example.ck_fashionshopadmin.client.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ck_fashionshopadmin.controller.AuthController

//////////////////////////////////////////////////
// 🌸 COMMON STYLE
//////////////////////////////////////////////////

val mainColor = Color(0xFFD81B60)

//////////////////////////////////////////////////
// 🌸 FORGOT PASSWORD
//////////////////////////////////////////////////

@Composable
fun ForgotPasswordScreen(navController: NavController) {

    val authController = remember { AuthController() }
    var email by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBFC)),
        contentAlignment = Alignment.Center
    ) {

        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text("Quên mật khẩu",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = mainColor)

            Spacer(modifier = Modifier.height(8.dp))

            Text("Nhập email để nhận mã xác nhận",
                fontSize = 13.sp,
                color = Color.Gray)

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(Color.White)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; error = null },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    if (error != null) {
                        Text(error!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (email.isBlank()) {
                                error = "Nhập email đi 😅"
                                return@Button
                            }

                            isLoading = true

                            authController.sendPasswordResetEmail(
                                email,
                                onSuccess = {
                                    isLoading = false
                                    success = true
                                },
                                onError = {
                                    isLoading = false
                                    error = it
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(mainColor)
                    ) {
                        if (isLoading)
                            CircularProgressIndicator(color = Color.White)
                        else
                            Text("Gửi mã")
                    }
                }
            }
        }

        if (success) {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Thành công") },
                text = { Text("Kiểm tra email để lấy mã nhé 💌") },
                confirmButton = {
                    Button(onClick = {
                        success = false
                        navController.navigate("login")
                    }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}

//////////////////////////////////////////////////
// 🌸 VERIFY CODE
//////////////////////////////////////////////////

@Composable
fun VerifyCodeScreen(navController: NavController, email: String) {

    val authController = remember { AuthController() }
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBFC))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.Default.ArrowBack, null)
        }

        Text("Xác nhận mã",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = mainColor)

        Spacer(modifier = Modifier.height(8.dp))

        Text("Mã đã gửi tới $email",
            color = Color.Gray,
            textAlign = TextAlign.Center)

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = code,
            onValueChange = { code = it; error = null },
            label = { Text("Mã xác nhận") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(16.dp),
            leadingIcon = {
                Icon(Icons.Default.Lock, null)
            }
        )

        if (error != null) {
            Text(error!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (code.isBlank()) {
                    error = "Nhập mã đi 😅"
                    return@Button
                }

                loading = true

                authController.verifyPasswordResetCode(
                    code,
                    onSuccess = {
                        loading = false
                        navController.navigate("resetPassword/$code")
                    },
                    onError = {
                        loading = false
                        error = it
                    }
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(mainColor)
        ) {
            if (loading)
                CircularProgressIndicator(color = Color.White)
            else
                Text("Xác nhận")
        }
    }
}

//////////////////////////////////////////////////
// 🌸 RESET PASSWORD
//////////////////////////////////////////////////

@Composable
fun ResetPasswordScreen(navController: NavController, code: String) {

    val authController = remember { AuthController() }

    var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBFC))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.Default.ArrowBack, null)
        }

        Text("Đặt lại mật khẩu",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = mainColor)

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = pass,
            onValueChange = { pass = it },
            label = { Text("Mật khẩu mới") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirm,
            onValueChange = { confirm = it },
            label = { Text("Nhập lại mật khẩu") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )

        if (error != null) {
            Text(error!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                when {
                    pass.isBlank() -> error = "Nhập mật khẩu"
                    pass.length < 6 -> error = "Ít nhất 6 ký tự"
                    pass != confirm -> error = "Không khớp"
                    else -> {
                        authController.confirmPasswordReset(
                            code,
                            pass,
                            onSuccess = { success = true },
                            onError = { error = it }
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(mainColor)
        ) {
            Text("Xác nhận")
        }
    }

    if (success) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Thành công") },
            text = { Text("Đổi mật khẩu thành công 🎉") },
            confirmButton = {
                Button(onClick = {
                    navController.navigate("login") {
                        popUpTo("login") { inclusive = true }
                    }
                }) {
                    Text("Đăng nhập")
                }
            }
        )
    }
}

