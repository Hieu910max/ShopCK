package com.example.ck_fashionshopadmin.client.views



import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    navController: NavController,
    productId: String,
    orderId: String
) {

    var rating by remember {
        mutableIntStateOf(5)
    }

    var comment by remember {
        mutableStateOf("")
    }

    val db = FirebaseFirestore.getInstance()

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Đánh giá sản phẩm")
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
                .padding(padding)
                .padding(20.dp)
        ) {

            Text(
                text = "Chất lượng sản phẩm"
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row {

                repeat(5) { index ->

                    IconButton(
                        onClick = {
                            rating = index + 1
                        }
                    ) {

                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint =
                                if (index < rating)
                                    Color(0xFFFFC107)
                                else
                                    Color.LightGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = comment,
                onValueChange = {
                    comment = it
                },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text("Nhập đánh giá...")
                },
                minLines = 4,
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {

                    val userId =
                        FirebaseAuth.getInstance()
                            .currentUser?.uid ?: ""

                    val review = hashMapOf(

                        "productId" to productId,

                        "orderId" to orderId,

                        "userId" to userId,

                        "rating" to rating,

                        "comment" to comment,

                        "createdAt" to System.currentTimeMillis()
                    )

                    db.collection("reviews")
                        .add(review)
                        .addOnSuccessListener {

                            navController.popBackStack()
                        }
                },

                modifier = Modifier.fillMaxWidth(),

                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryPink2
                ),

                shape = RoundedCornerShape(16.dp)
            ) {

                Text("Gửi đánh giá")
            }
        }
    }
}