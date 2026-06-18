package com.example.ck_fashionshopadmin.client.views

import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.ck_fashionshopadmin.controller.UserController
import com.example.ck_fashionshopadmin.model.User
import kotlinx.coroutines.launch
import java.io.InputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    userController: UserController = UserController()
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var user by remember {
        mutableStateOf(User("", "", "", "", "", ""))
    }

    var selectedImageBase64 by remember {
        mutableStateOf("")
    }

    ////////////////// LOAD USER //////////////////

    LaunchedEffect(Unit) {

        val currentUser = userController.getCurrentUser()

        if (currentUser != null) {
            user = currentUser
        }
    }

    ////////////////// PICK IMAGE //////////////////

    val pickImage = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->

        uri?.let {

            try {

                val inputStream: InputStream? =
                    context.contentResolver.openInputStream(it)

                val bytes =
                    inputStream?.readBytes()

                inputStream?.close()

                if (bytes != null) {

                    selectedImageBase64 =
                        Base64.encodeToString(
                            bytes,
                            Base64.DEFAULT
                        )
                }

            } catch (e: Exception) {

                Toast.makeText(
                    context,
                    e.message,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    ////////////////// UI //////////////////

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Edit Profile")
                },

                navigationIcon = {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {

                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = null
                        )
                    }
                }
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background2)
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(20.dp),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            ////////////////// IMAGE //////////////////

            val imageToShow =
                if (selectedImageBase64.isNotEmpty())
                    selectedImageBase64
                else
                    user.photoUrl

            val bitmap = remember(imageToShow) {

                try {

                    if (imageToShow.isNotEmpty()
                        && !imageToShow.startsWith("http")
                    ) {

                        val decodedBytes =
                            Base64.decode(
                                imageToShow,
                                Base64.DEFAULT
                            )

                        BitmapFactory.decodeByteArray(
                            decodedBytes,
                            0,
                            decodedBytes.size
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
                        .size(120.dp)
                        .clip(CircleShape)
                )

            } else {

                AsyncImage(
                    model = imageToShow,
                    contentDescription = null,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    pickImage.launch("image/*")
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryPink2
                )
            ) {

                Text("Change Photo")
            }

            Spacer(modifier = Modifier.height(24.dp))

            ////////////////// INPUT //////////////////

            OutlinedTextField(
                value = user.name,
                onValueChange = {
                    user = user.copy(name = it)
                },
                label = {
                    Text("Full Name")
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = user.email,
                onValueChange = {
                    user = user.copy(email = it)
                },
                label = {
                    Text("Email")
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = user.phone,
                onValueChange = {
                    user = user.copy(phone = it)
                },
                label = {
                    Text("Phone")
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = user.address,
                onValueChange = {
                    user = user.copy(address = it)
                },
                label = {
                    Text("Address")
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(30.dp))

            ////////////////// SAVE //////////////////

            Button(

                onClick = {

                    scope.launch {

                        try {

                            userController.updateUser(

                                user.id,

                                user.name,

                                user.email,

                                user.phone,

                                user.address,

                                if (selectedImageBase64.isNotEmpty())
                                    selectedImageBase64
                                else
                                    user.photoUrl,

                                user.role
                            )

                            Toast.makeText(
                                context,
                                "Cập nhật thành công",
                                Toast.LENGTH_SHORT
                            ).show()

                            navController.popBackStack()

                        } catch (e: Exception) {

                            Toast.makeText(
                                context,
                                e.message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),

                shape = RoundedCornerShape(16.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryPink2
                )
            ) {

                Text("Save")
            }
        }
    }
}