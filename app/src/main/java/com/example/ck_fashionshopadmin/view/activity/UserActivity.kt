package com.example.ck_fashionshopadmin.view.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ck_fashionshopadmin.controller.UserController
import com.example.ck_fashionshopadmin.model.User
import com.example.ck_fashionshopadmin.view.components.UserItem
import com.google.firebase.firestore.FirebaseFirestore
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.lazy.LazyRow
class UserActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val context = LocalContext.current
            val controller = UserController()
            val db = FirebaseFirestore.getInstance()
            var users by remember {
                mutableStateOf(listOf<User>())
            }

            var searchText by remember {
                mutableStateOf("")
            }
            var selectedFilter by remember {
                mutableStateOf("Tất cả")
            }
            val filters = listOf(
                "Tất cả",
                "active",
                "blocked",
                "admin"
            )
            DisposableEffect(Unit) {

                val listener = controller.listenUsers(

                    onChange = { updatedUsers ->

                        users = updatedUsers.map { user ->

                            user.copy(
                                totalOrders = user.totalOrders,
                                totalSpent = user.totalSpent
                            )
                        }
                    },

                    onError = {
                        println(it)
                    }
                )

                onDispose {
                    listener.remove()
                }
            }

            val filteredUsers = users.filter {

                val matchSearch =
                    it.name.contains(searchText, true) ||
                            it.email.contains(searchText, true)

                val matchFilter =
                    selectedFilter == "Tất cả" ||

                            it.status.equals(selectedFilter, true) ||

                            it.role.equals(selectedFilter, true)

                matchSearch && matchFilter
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8F8F8))
            ) {

                // HEADER
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = 18.dp,
                            start = 16.dp,
                            end = 16.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(
                                Color.White,
                                CircleShape
                            )
                            .clickable {
                                finish()
                            },
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = null
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {

                        Text(
                            text = "Quản lý người dùng",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Quản lý tài khoản hệ thống",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // SEARCH
                OutlinedTextField(
                    value = searchText,
                    onValueChange = {
                        searchText = it
                    },
                    placeholder = {
                        Text("Tìm kiếm người dùng...")
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, null)
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFD81B60),
                        unfocusedBorderColor = Color.LightGray
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {

                    items(filters) { filter ->

                        val isSelected =
                            selectedFilter == filter

                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected)
                                        Color(0xFFFCE4EC)
                                    else
                                        Color.White,
                                    RoundedCornerShape(50)
                                )
                                .clickable {
                                    selectedFilter = filter
                                }
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 10.dp
                                )
                        ) {

                            Text(
                                text = filter,
                                color =
                                    if (isSelected)
                                        Color(0xFFD81B60)
                                    else
                                        Color.Gray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                // LIST
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    )
                ) {

                    items(filteredUsers) { user ->

                        UserItem(
                            user = user,

                            onToggleStatus = {

                                val newStatus =
                                    if (user.status == "active")
                                        "blocked"
                                    else
                                        "active"

                                db.collection("users")
                                    .document(user.documentId)
                                    .update(
                                        "status",
                                        newStatus
                                    )
                            },

                            onClick = {

                                val intent = Intent(
                                    context,
                                    UserDetailActivity::class.java
                                )

                                intent.putExtra(
                                    "userId",
                                    user.documentId
                                )

                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }
        }
    }
}