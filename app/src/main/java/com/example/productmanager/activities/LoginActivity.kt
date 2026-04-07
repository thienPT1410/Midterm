package com.example.productmanager.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.productmanager.R
import com.example.productmanager.firebase.FirebaseManager
import com.example.productmanager.models.AppUser
import com.example.productmanager.utils.sendWelcomeEmail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RegisterActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            // Quản lý State cho các ô nhập liệu và trạng thái Loading
            var email by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }
            var confirm by remember { mutableStateOf("") }
            var isLoading by remember { mutableStateOf(false) }

            Box(modifier = Modifier.fillMaxSize()) {
                // Background và Overlay đen mờ
                Image(
                    painter = painterResource(id = R.drawable.bg_auth),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)))

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()), // Thêm cuộn để tránh bàn phím che mất nút
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "TẠO TÀI KHOẢN",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 32.dp)
                    )

                    // Ô nhập Email
                    TextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)),
                        placeholder = { Text("Email") },
                        leadingIcon = { Icon(painterResource(id = R.drawable.ic_email), contentDescription = null) },
                        colors = TextFieldDefaults.textFieldColors(
                            backgroundColor = Color.White.copy(alpha = 0.8f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Ô nhập Mật khẩu
                    TextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)),
                        placeholder = { Text("Mật khẩu") },
                        visualTransformation = PasswordVisualTransformation(),
                        leadingIcon = { Icon(painterResource(id = R.drawable.ic_lock), contentDescription = null) },
                        colors = TextFieldDefaults.textFieldColors(
                            backgroundColor = Color.White.copy(alpha = 0.8f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Ô Xác nhận mật khẩu
                    TextField(
                        value = confirm,
                        onValueChange = { confirm = it },
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)),
                        placeholder = { Text("Xác nhận mật khẩu") },
                        visualTransformation = PasswordVisualTransformation(),
                        leadingIcon = { Icon(painterResource(id = R.drawable.ic_lock), contentDescription = null) },
                        colors = TextFieldDefaults.textFieldColors(
                            backgroundColor = Color.White.copy(alpha = 0.8f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )

                    // Nút Đăng ký (Có tích hợp Vòng xoay Loading)
                    Button(
                        onClick = {
                            if (email.isEmpty() || password.isEmpty()) {
                                Toast.makeText(this@RegisterActivity, "Vui lòng nhập đầy đủ", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (password != confirm) {
                                Toast.makeText(this@RegisterActivity, "Mật khẩu không khớp", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            isLoading = true // Bật trạng thái Loading

                            FirebaseManager.auth.createUserWithEmailAndPassword(email, password)
                                .addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        val uid = FirebaseManager.auth.currentUser!!.uid
                                        val user = AppUser(uid = uid, email = email, role = "user")

                                        FirebaseManager.usersCollection.document(uid).set(user)
                                            .addOnSuccessListener {
                                                Toast.makeText(this@RegisterActivity, "Đăng ký thành công", Toast.LENGTH_SHORT).show()

                                                // KÍCH HOẠT GỬI MAIL NGẦM
                                                val userName = email.substringBefore("@")
                                                lifecycleScope.launch(Dispatchers.IO) {
                                                    sendWelcomeEmail(email, userName)
                                                }

                                                startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                                                finish()
                                            }
                                    } else {
                                        isLoading = false // Tắt Loading nếu lỗi
                                        Toast.makeText(this@RegisterActivity, "Lỗi: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp).height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFF4511E)),
                        enabled = !isLoading // Khóa nút khi đang tải
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        } else {
                            Text("ĐĂNG KÝ", color = Color.White, fontSize = 16.sp)
                        }
                    }

                    // Dòng chữ chuyển sang Đăng nhập
                    Text(
                        text = "Đã có tài khoản? Đăng nhập",
                        color = Color.White,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .padding(top = 20.dp)
                            .clickable(enabled = !isLoading) { finish() }
                    )
                }
            }
        }
    }
}