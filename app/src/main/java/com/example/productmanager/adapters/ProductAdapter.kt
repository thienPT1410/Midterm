package com.example.productmanager.ui.components

import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.productmanager.R
import com.example.productmanager.models.Product
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ProductItem(
    product: Product,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    // 1. Xử lý ảnh Base64 hoặc URL để đưa vào thư viện Coil
    val imageModel = remember(product.imageUrl) {
        if (product.imageUrl.isEmpty()) {
            R.drawable.ic_image_placeholder // Ảnh mặc định nếu trống
        } else {
            try {
                // Thử giải mã Base64 sang mảng Byte (Coil đọc mảng Byte rất tốt)
                Base64.decode(product.imageUrl, Base64.DEFAULT)
            } catch (e: Exception) {
                // Nếu không phải Base64 (ví dụ là link https://), cứ để nguyên chuỗi
                product.imageUrl
            }
        }
    }

    // 2. Định dạng tiền tệ Việt Nam (VNĐ)
    val formattedPrice = remember(product.price) {
        val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
        formatter.format(product.price)
    }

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
            // Hiển thị ảnh bằng Coil (Thay cho Glide)
            AsyncImage(
                model = imageModel,
                contentDescription = "Ảnh sản phẩm",
                placeholder = painterResource(id = R.drawable.ic_image_placeholder),
                error = painterResource(id = R.drawable.ic_broken_image),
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
                    text = product.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1D1B20),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Surface(
                    color = Color(0xFFF0F0F0),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Text(
                        text = product.category,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 12.sp,
                        color = Color(0xFF49454F)
                    )
                }

                Text(
                    text = formattedPrice,
                    color = Color(0xFFDB4A0D),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            }

            // Chỉ hiển thị nút Sửa/Xóa nếu là Admin
            if (isAdmin) {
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
}