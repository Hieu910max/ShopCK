package com.example.ck_fashionshopadmin.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ck_fashionshopadmin.model.Product
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.ck_fashionshopadmin.R
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Image
import androidx.compose.ui.unit.sp

fun formatPrice(price: Double): String {
    return "%,d đ".format(price.toLong()).replace(",", ".")
}
@Composable
fun ProductItem(
    product: Product,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(Color.White),
        elevation = CardDefaults.cardElevation(5.dp),
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier.padding(12.dp)
        ) {

            // 🔥 IMAGE
            if (product.images.isNotEmpty()) {

                LazyRow(
                    modifier = Modifier
                        .size(95.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(product.images) { img ->
                        AsyncImage(
                            model = img,
                            contentDescription = null,
                            modifier = Modifier
                                .size(95.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

            } else {

                // fallback icon
                Box(
                    modifier = Modifier
                        .size(95.dp)
                        .background(Color.LightGray, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Image, null)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                // 🔥 TITLE + ID
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium
                    )

//                    Text(
//                        text = "SP-" + product.displayId.takeLast(4),
//                        color = Color.Gray,
//                        style = MaterialTheme.typography.bodySmall
//                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // 🔥 DESCRIPTION
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(6.dp))

                // 🔥 PRICE
                Text(
                    text = formatPrice(product.price),
                    color = Color(0xFFD81B60),
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(6.dp))


                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // 🔥 STOCK TAG
                    Box(
                        modifier = Modifier
                            .background(
                                if (product.quantity > 0)
                                    Color(0xFFE8F5E9)
                                else
                                    Color(0xFFFFEBEE),
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (product.quantity > 0)
                                "Còn hàng: ${product.quantity}"
                            else
                                "Hết hàng",
                            color = if (product.quantity > 0)
                                Color(0xFF2E7D32)
                            else
                                Color.Red,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // 🔥 CATEGORY TAG
                    Box(
                        modifier = Modifier
                            .background(
                                Color(0xFFFCE4EC),
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text =
                                when(product.loai) {

                                    1L -> "Thời trang nữ"

                                    2L -> "Thời trang nam"

                                    else -> "Phụ kiện"
                                },
                            color = Color(0xFFD81B60),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // 🔥 ACTION BUTTONS
            Column(
                verticalArrangement = Arrangement.SpaceBetween
            ) {

                IconButton(onClick = onEditClick) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = null,
                        tint = Color(0xFFD81B60)
                    )
                }

                IconButton(onClick = onDeleteClick){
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