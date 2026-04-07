package com.example.productmanager.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.productmanager.R

@Composable
fun ProductItem(
    productName: String,
    category: String,
    price: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = 3.dp,
        backgroundColor = Color.White
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ảnh sản phẩm (ShapeableImageView)
            Image(
                painter = painterResource(id = R.drawable.ic_image_placeholder),
                contentDescription = "Ảnh sản phẩm",
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                Text(
                    text = productName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1D1B20)
                )
                // Tag Loại sản phẩm
                Surface(
                    color = Color(0xFFF0F0F0),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Text(
                        text = category,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 12.sp,
                        color = Color(0xFF49454F)
                    )
                }
                // Giá tiền (màu cam đặc trưng)
                Text(
                    text = price,
                    color = Color(0xFFDB4A0D),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            }

            // Cột nút điều khiển
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onEdit) {
                    Icon(painterResource(id = R.drawable.ic_edit), contentDescription = "Sửa", tint = Color.Gray)
                }
                IconButton(onClick = onDelete) {
                    Icon(painterResource(id = R.drawable.ic_delete), contentDescription = "Xóa", tint = Color(0xFFE53935))
                }
            }
        }
    }
}