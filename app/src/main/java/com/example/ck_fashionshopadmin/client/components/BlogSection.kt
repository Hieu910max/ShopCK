package com.example.ck_fashionshopadmin.client.components



import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

data class BlogItem(
    val title: String,
    val category: String,
    val imageUrl: String
)

@Composable
fun BlogSection() {
    val blogs = listOf(
        BlogItem(
            "Phối Đồ Oversize Chuẩn Fashion Hàn Quốc",
            "Fashion Trends",
            "https://myimg.org/ib/5bWPQXAHTRr4tqL_1778937769.png"
        ),
        BlogItem(
            "Local Brand Việt Nam Đang Gây Sốt",
            "Local Brand",
            "https://myimg.org/ib/Xcph6fuKMxFKUOw_1778937835.png"
        ),
        BlogItem(
            "Style Nàng Thơ Hàn Quốc Đang Viral",
            "Korean Style",
            "https://myimg.org/ib/5jTQlWMJL5MDlQA_1778937967.png"
        ),
        BlogItem(
            "10 Xu Hướng Streetwear Hot Nhất 2026",
            "Fashion Trends",
            "https://myimg.org/ib/0ILMZKlhWMywp3k_1778938101.png"
        ),
        BlogItem(
            "Quiet Luxury Là Gì? Vì Sao Gen Z Mê?",
            "Luxury Fashion",
            "https://myimg.org/ib/kDxocoy2dl83cLI_1778938180.png"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Blog",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(
                text = "See all",
                color = Color.Gray,
                fontSize = 14.sp
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(blogs) { blog ->
                BlogCard(blog)
            }
        }
    }
}

@Composable
fun BlogCard(blog: BlogItem) {
    Card(
        modifier = Modifier
            .width(280.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column {
            AsyncImage(
                model = blog.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = blog.category,
                color = Color.Gray,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Text(
                text = blog.title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                maxLines = 2,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }
    }
}
