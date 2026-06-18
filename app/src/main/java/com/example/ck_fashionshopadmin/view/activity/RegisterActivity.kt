package com.example.ck_fashionshopadmin.view.activity

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ck_fashionshopadmin.controller.AuthController

class RegisterActivity : ComponentActivity() {

    private val controller = AuthController()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            RegisterScreen()
        }
    }

    @Composable
    fun RegisterScreen() {

        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFDE4EC),
                            Color(0xFFF8BBD0)
                        )
                    )
                )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "Sign Up",
                    color = Color(0xFFD81B60),
                    fontSize = 28.sp
                )

                Spacer(modifier = Modifier.height(30.dp))

                TextField(value = name, onValueChange = { name = it }, placeholder = { Text("Full Name") })
                Spacer(modifier = Modifier.height(10.dp))

                TextField(value = email, onValueChange = { email = it }, placeholder = { Text("Email") })
                Spacer(modifier = Modifier.height(10.dp))

                TextField(value = password, onValueChange = { password = it }, placeholder = { Text("Password") })
                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        controller.register(
                            email,
                            password,
                            name,
                            onSuccess = {
                                Toast.makeText(
                                    this@RegisterActivity,
                                    "Register OK",
                                    Toast.LENGTH_SHORT
                                ).show()
                                finish()
                            },
                            onError = {
                                Toast.makeText(
                                    this@RegisterActivity,
                                    it,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE91E63)
                    )
                ) {
                    Text("Sign Up")
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Already have an account? Log In",
                    color = Color.Gray,
                    modifier = Modifier.clickable {
                        finish()
                    }
                )
            }
        }
    }
}