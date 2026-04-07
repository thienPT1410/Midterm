package com.example.productmanager.ui.components

import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.productmanager.R
import com.example.productmanager.models.Product

@Composable
fun ProductDialog(
    product: Product?,
    selectedImageUri: Uri?,
    onSelectImageClick: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, priceStr: String) -> Unit
) {
    // Tự động điền dữ liệu nếu đang ở chế độ Sửa sản phẩm
    var name by remember { mutableStateOf(product?.name ?: "") }
    var category by remember { mutableStateOf(product?.category ?: "") }
    var price by remember {
        val currentPrice = product?.price
        mutableStateOf(
            if (currentPrice == null || currentPrice == 0.0) ""
            else if (currentPrice % 1.0 == 0.0) currentPrice.toInt().toString()
            else currentPrice.toString()
        )
    }

    // Xử lý hiển thị ảnh Preview (từ máy hoặc từ Base64 cũ)
    val imageModel = remember(selectedImageUri, product?.imageUrl) {
        when {
            selectedImageUri != null -> selectedImageUri
            product?.imageUrl?.isNotEmpty() == true -> {
                try {
                    Base64.decode(product.imageUrl, Base64.DEFAULT)
                } catch (e: Exception) {
                    product.imageUrl
                }
            }
            else -> null
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = if (product == null) "Thêm sản phẩm" else "Sửa sản phẩm",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên sản phẩm") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Loại sản phẩm") },
                    // Đã sửa lỗi double modifier
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )

                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Giá (VNĐ)") },
                    // Đã sửa lỗi double modifier
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )

                OutlinedButton(
                    onClick = onSelectImageClick,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Chọn ảnh từ máy", color = Color.Black)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = imageModel,
                        contentDescription = "Preview ảnh",
                        placeholder = painterResource(id = R.drawable.ic_image_placeholder),
                        error = painterResource(id = R.drawable.ic_image_placeholder),
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Hủy", color = Color.Black, fontSize = 16.sp)
                    }
                    Button(
                        onClick = { onSave(name, category, price) },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFF4511E)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text("Lưu", color = Color.White)
                    }
                }
            }
        }
    }
}