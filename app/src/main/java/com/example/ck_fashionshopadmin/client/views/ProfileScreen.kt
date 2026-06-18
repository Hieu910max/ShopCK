package com.example.ck_fashionshopadmin.client.views

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil.compose.AsyncImage
import com.example.ck_fashionshopadmin.controller.UserController
import com.example.ck_fashionshopadmin.model.User

val PrimaryPink2 = Color(0xFFD81B60)
val Background2 = Color(0xFFF8F8F8)

@Composable
fun ProfileScreen(
    navController: NavController,
    userController: UserController = UserController()
) {

    var user by remember {
        mutableStateOf(User())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    //////////////////////////////////////////////////
    // 🔥 AUTO RELOAD KHI QUAY LẠI SCREEN
    //////////////////////////////////////////////////

    val currentBackStack by navController.currentBackStackEntryAsState()

    LaunchedEffect(currentBackStack) {

        loading = true

        val currentUser =
            userController.getCurrentUser()

        if (currentUser != null) {

            user = currentUser
        }

        loading = false
    }

    //////////////////////////////////////////////////
    // 🔥 LOADING
    //////////////////////////////////////////////////

    if (loading) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            CircularProgressIndicator()
        }

        return
    }

    //////////////////////////////////////////////////
    // 🔥 UI
    //////////////////////////////////////////////////

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background2)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        //////////////////////////////////////////////////
        // 🔥 PROFILE IMAGE
        //////////////////////////////////////////////////

        val bitmap = remember(user.photoUrl) {

            try {

                if (
                    user.photoUrl.isNotEmpty() &&
                    !user.photoUrl.startsWith("http")
                ) {

                    val bytes =
                        Base64.decode(
                            user.photoUrl,
                            Base64.DEFAULT
                        )

                    BitmapFactory.decodeByteArray(
                        bytes,
                        0,
                        bytes.size
                    )

                } else {

                    null
                }

            } catch (e: Exception) {

                null
            }
        }

        if (bitmap != null) {

            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,

                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
            )

        } else {

            AsyncImage(
                model = user.photoUrl,
                contentDescription = null,

                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape),

                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        //////////////////////////////////////////////////
        // 🔥 USER INFO
        //////////////////////////////////////////////////

        Text(
            text = user.name,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = user.email,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(30.dp))

        //////////////////////////////////////////////////
        // 🔥 MENU
        //////////////////////////////////////////////////

        ProfileMenuItem(
            icon = Icons.Default.Edit,
            title = "Edit Profile"
        ) {

            navController.navigate("edit_profile")
        }

        ProfileMenuItem(
            icon = Icons.Default.ShoppingBag,
            title = "My Orders"
        ) {

            navController.navigate("my_orders")
        }

        ProfileMenuItem(
            icon = Icons.Default.LocationOn,
            title = "Manage Address"
        ) {

        }

        ProfileMenuItem(
            icon = Icons.Default.Info,
            title = "Help & Support"
        ) {

        }

        ProfileMenuItem(
            icon = Icons.Default.ExitToApp,
            title = "Log out",
            isLogout = true
        ) {

            userController.logout()

            navController.navigate("login") {

                popUpTo(0)
            }
        }
    }
}

//////////////////////////////////////////////////
// 🔥 MENU ITEM
//////////////////////////////////////////////////

@Composable
fun ProfileMenuItem(

    icon: androidx.compose.ui.graphics.vector.ImageVector,

    title: String,

    isLogout: Boolean = false,

    onClick: () -> Unit
) {

    Card(

        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable {

                onClick()
            },

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(

                imageVector = icon,

                contentDescription = null,

                tint =
                    if (isLogout)
                        Color.Red
                    else
                        PrimaryPink2
            )

            Spacer(modifier = Modifier.width(14.dp))

            Text(

                text = title,

                modifier = Modifier.weight(1f),

                fontSize = 16.sp,

                color =
                    if (isLogout)
                        Color.Red
                    else
                        Color.Black
            )

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}