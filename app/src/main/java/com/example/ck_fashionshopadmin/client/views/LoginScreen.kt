package com.example.ck_fashionshopadmin.client.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
//import androidx.lint.kotlin.metadata.Visibility
import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext

import com.google.android.gms.auth.api.signin.*
import com.google.android.gms.common.api.ApiException
import androidx.navigation.NavController

import kotlinx.coroutines.launch
// 👉 IMPORT CỦA BẠN (NHỚ ĐÚNG PACKAGE)
import com.example.ck_fashionshopadmin.R
import com.example.ck_fashionshopadmin.controller.AuthController
import com.example.ck_fashionshopadmin.controller.LoginResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    navController: NavController,
    authController: AuthController,
    signIn: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val googleSignInClient = remember {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("257898771937-qbb4fhhabo4qf1v3d7302k504tivj39i.apps.googleusercontent.com")
            .requestEmail()
            .build()

        GoogleSignIn.getClient(context, options)
    }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->

        if (result.resultCode == Activity.RESULT_OK) {

            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)

            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account.idToken ?: return@rememberLauncherForActivityResult

                coroutineScope.launch {
                    val loginResult = authController.signInWithGoogle(idToken)

                    if (loginResult is LoginResult.Success) {
                        navController.navigate("main") {
                            popUpTo("login") { inclusive = true }
                        }
                    } else {
                        snackbarHostState.showSnackbar("Đăng nhập Google thất bại")
                    }
                }

            } catch (e: Exception) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Lỗi: ${e.message}")
                }
            }
        }
    }
    val mainColor = Color(0xFFD81B60)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBFC)) // 🌸 nền trắng hồng nhẹ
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

            // 🌸 ẢNH (bo mềm)
            Image(
                painter = painterResource(id = R.drawable.thuonghieu),
                contentDescription = null,
                modifier = Modifier
                    .size(180.dp)
                    .clip(RoundedCornerShape(24.dp))
            )

            Spacer(modifier = Modifier.height(30.dp))

            // 🌸 TITLE
            Text(
                text = "Chào mừng trở lại",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = mainColor
            )

            Text(
                text = "Đăng nhập để tiếp tục mua sắm 💖",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(30.dp))

            // 🌸 CARD FORM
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

                    // 📧 EMAIL
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            loginError = null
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

                    // 🔒 PASSWORD
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            loginError = null
                        },
                        label = { Text("Mật khẩu") },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, null, tint = mainColor)
                        },
                        trailingIcon = {
                            IconButton(onClick = {
                                passwordVisible = !passwordVisible
                            }) {
                                Icon(
                                    if (passwordVisible) Icons.Default.VisibilityOff
                                    else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = Color.Gray
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible)
                            VisualTransformation.None
                        else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = mainColor,
                            unfocusedBorderColor = Color(0xFFE0E0E0)
                        )
                    )

                    // ❌ ERROR
                    if (loginError != null) {
                        Text(
                            text = loginError!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }

                    // 🔥 BUTTON LOGIN
                    Button(
                        onClick = {
                            if (email.isBlank() || password.isBlank()) {
                                loginError = "Vui lòng nhập đầy đủ"
                                return@Button
                            }

                            coroutineScope.launch {
                                isLoading = true
                                loginError = null

                                when (val result = authController.login(email, password)) {
                                    is LoginResult.Success -> {

                                        val uid = FirebaseAuth.getInstance().currentUser?.uid

                                        if (uid != null) {

                                            FirebaseFirestore.getInstance()
                                                .collection("users")
                                                .document(uid)
                                                .get()
                                                .addOnSuccessListener { document ->

                                                    val role = document.getString("role")

                                                    if (role == "admin") {

                                                        // 👉 sang ADMIN
                                                        context.startActivity(
                                                            android.content.Intent(
                                                                context,
                                                                com.example.ck_fashionshopadmin.view.activity.DashboardActivity::class.java
                                                            )
                                                        )

                                                        (context as Activity).finish()

                                                    } else {

                                                        // 👉 sang USER
                                                        navController.navigate("home") {
                                                            popUpTo("login") { inclusive = true }
                                                        }
                                                    }
                                                }
                                        }
                                    }

                                    is LoginResult.Error -> {
                                        loginError = result.message
                                        snackbarHostState.showSnackbar(result.message)
                                    }
                                }
                                isLoading = false
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = mainColor)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White
                            )
                        } else {
                            Text("Đăng nhập", fontWeight = FontWeight.Medium)
                        }
                    }

                    // 🌸 LINKS
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { navController.navigate("forgot_password") }) {
                            Text("Quên mật khẩu?", color = mainColor)
                        }

                        TextButton(onClick = { navController.navigate("signup") }) {
                            Text("Đăng ký", color = mainColor)
                        }
                    }

                    // 🌸 GOOGLE
                    Text(
                        "Hoặc đăng nhập với",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Button(
                        onClick = {
                            launcher.launch(googleSignInClient.signInIntent)
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(2.dp),
                        modifier = Modifier
                            .size(60.dp)
                            .align(Alignment.CenterHorizontally)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.google),
                            contentDescription = null,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}