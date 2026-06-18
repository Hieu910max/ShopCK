package com.example.ck_fashionshopadmin.client.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ck_fashionshopadmin.controller.FavoriteController
import com.example.ck_fashionshopadmin.model.Favorite

// 🌸 PASTEL COLORS
val PastelPink = Color(0xFFFFE4EC)
val MainPink = Color(0xFFFF6F91)
val SoftWhite = Color(0xFFFFFBFC)

@Composable
fun FavoriteScreen(

    favoriteController: FavoriteController =
        FavoriteController()
) {

    var favorites by remember {

        mutableStateOf<List<Favorite>>(emptyList())
    }

    ////////////////// LOAD FAVORITES //////////////////

    LaunchedEffect(Unit) {

        favoriteController.getFavorites {

            favorites = it
        }
    }

    ////////////////// UI //////////////////

    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(PastelPink)
    ) {

        ////////////////// HEADER //////////////////

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 12.dp),
            contentAlignment = Alignment.Center
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    Icons.Default.Favorite,
                    contentDescription = null,
                    tint = MainPink
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "My Favorites",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MainPink,
                    textAlign = TextAlign.Center
                )
            }
        }

        ////////////////// EMPTY //////////////////

        if (favorites.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        tint = MainPink,
                        modifier = Modifier.size(70.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text = "Chưa có sản phẩm yêu thích",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = "Hãy thêm sản phẩm bạn thích 💖",
                        color = Color.Gray
                    )
                }
            }

        } else {

            ////////////////// LIST //////////////////

            LazyColumn(

                modifier = Modifier.fillMaxSize(),

                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),

                verticalArrangement =
                    Arrangement.spacedBy(14.dp)
            ) {

                items(favorites) { item ->

                    Card(

                        shape = RoundedCornerShape(24.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = SoftWhite
                        ),

                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 6.dp
                        ),

                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Row(

                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            ////////////////// IMAGE //////////////////

                            AsyncImage(

                                model = item.productImage,

                                contentDescription = null,

                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(
                                        RoundedCornerShape(20.dp)
                                    ),

                                contentScale =
                                    ContentScale.Crop
                            )

                            Spacer(
                                modifier = Modifier.width(14.dp)
                            )

                            ////////////////// INFO //////////////////

                            Column(

                                modifier = Modifier.weight(1f)
                            ) {

                                Text(

                                    text = item.productName,

                                    fontWeight = FontWeight.Bold,

                                    fontSize = 17.sp,

                                    maxLines = 2
                                )

                                Spacer(
                                    modifier = Modifier.height(8.dp)
                                )

                                Text(

                                    text =
                                        "%,.0f đ".format(
                                            item.productPrice
                                        ),

                                    color = MainPink,

                                    fontWeight =
                                        FontWeight.Bold,

                                    fontSize = 18.sp
                                )

                                Spacer(
                                    modifier = Modifier.height(10.dp)
                                )

                                Row(
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    Icon(
                                        Icons.Default.Favorite,
                                        contentDescription = null,
                                        tint = MainPink,
                                        modifier =
                                            Modifier.size(18.dp)
                                    )

                                    Spacer(
                                        modifier =
                                            Modifier.width(6.dp)
                                    )

                                    Text(
                                        text = "Loved",
                                        color = Color.Gray,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            ////////////////// DELETE BUTTON //////////////////

                            Card(

                                modifier = Modifier.size(42.dp),

                                shape = CircleShape,

                                colors = CardDefaults.cardColors(
                                    containerColor =
                                        Color(0xFFFFEBEE)
                                )
                            ) {

                                IconButton(

                                    onClick = {

                                        favoriteController
                                            .removeFavorite(
                                                item.productId
                                            )
                                    }

                                ) {

                                    Icon(

                                        Icons.Default.Delete,

                                        contentDescription = null,

                                        tint = Color.Red
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}