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
import com.example.productmanager.R
import com.example.productmanager.firebase.FirebaseManager

class LoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Kiểm tra nếu đã đăng nhập thì vào thẳng MainActivity
        if (FirebaseManager.auth.currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContent {
            var email by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }
            var isLoading by remember { mutableStateOf(false) }

            Box(modifier = Modifier.fillMaxSize()) {
                // Background và lớp phủ đen mờ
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
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "ĐĂNG NHẬP",
                        fontSize = 32.sp,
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

                    // Nút Đăng nhập
                    Button(
                        onClick = {
                            if (email.isEmpty() || password.isEmpty()) {
                                Toast.makeText(this@LoginActivity, "Vui lòng nhập đầy đủ", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            isLoading = true
                            FirebaseManager.auth.signInWithEmailAndPassword(email, password)
                                .addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                                        finish()
                                    } else {
                                        isLoading = false
                                        Toast.makeText(this@LoginActivity, "Sai tài khoản hoặc mật khẩu", Toast.LENGTH_SHORT).show()
                                    }
                                }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp)
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFF4511E)),
                        enabled = !isLoading // Vô hiệu hóa nút khi đang tải
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        } else {
                            Text("ĐĂNG NHẬP", color = Color.White, fontSize = 16.sp)
                        }
                    }

                    // Nút chuyển sang Đăng ký
                    Text(
                        text = "Chưa có tài khoản? Đăng ký ngay",
                        color = Color.White,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .padding(top = 20.dp)
                            .clickable(enabled = !isLoading) {
                                startActivity(Intent(this@LoginActivity, RegisterActivity::class.java))
                            }
                    )
                }
            }
        }
    }
}