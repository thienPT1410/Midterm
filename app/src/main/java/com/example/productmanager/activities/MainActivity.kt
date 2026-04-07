package com.example.productmanager.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.productmanager.firebase.FirebaseManager
import com.example.productmanager.models.AppUser
import com.example.productmanager.models.Product
import com.example.productmanager.repositories.ProductRepository
// Nhớ thay đổi đường dẫn import này cho đúng với thư mục chứa ProductDialog và ProductItem của bạn
import com.example.productmanager.ui.components.ProductDialog
import com.example.productmanager.ui.components.ProductItem
import com.example.productmanager.viewmodels.ProductViewModel
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: ProductViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Khởi tạo ViewModel
        val repo = ProductRepository()
        viewModel = ProductViewModel(repo)

        setContent {
            val context = LocalContext.current
            val scaffoldState = rememberScaffoldState()
            val coroutineScope = rememberCoroutineScope()

            // 2. Quản lý State của màn hình
            var isAdmin by remember { mutableStateOf(false) }
            var isCheckingRole by remember { mutableStateOf(true) }
            val products by viewModel.products.observeAsState(emptyList())

            // State cho Dialog Thêm/Sửa
            var showEditDialog by remember { mutableStateOf(false) }
            var editingProduct by remember { mutableStateOf<Product?>(null) }
            var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

            // State cho Dialog Xác nhận xóa
            var productToDelete by remember { mutableStateOf<Product?>(null) }

            // 3. Khởi tạo Launcher chọn ảnh
            val pickImageLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri: Uri? ->
                uri?.let {
                    selectedImageUri = it
                    android.util.Log.d("DEBUG_PICK", "Đã nhận được Uri: $it")
                }
            }

            // 4. Kiểm tra quyền Admin ngay khi mở app
            LaunchedEffect(Unit) {
                val currentUser = FirebaseManager.auth.currentUser
                if (currentUser == null) {
                    navigateToLogin()
                } else {
                    try {
                        val doc = FirebaseManager.usersCollection.document(currentUser.uid).get().await()
                        val user = doc.toObject(AppUser::class.java)
                        isAdmin = (user?.role == "admin")
                        if (isAdmin) {
                            Toast.makeText(context, "Chào Admin!", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        isAdmin = false
                    } finally {
                        isCheckingRole = false
                    }
                }
            }

            // Theo dõi thông báo lỗi từ ViewModel
            val message by viewModel.message.observeAsState()
            LaunchedEffect(message) {
                message?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
            }

            // 5. Giao diện chính (Scaffold + Drawer)
            if (!isCheckingRole) {
                Scaffold(
                    scaffoldState = scaffoldState,
                    topBar = {
                        TopAppBar(
                            title = { Text("Quản lý sản phẩm", color = Color.White) },
                            backgroundColor = Color(0xFFDB4A0D),
                            navigationIcon = {
                                IconButton(onClick = { coroutineScope.launch { scaffoldState.drawerState.open() } }) {
                                    Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
                                }
                            }
                        )
                    },
                    drawerContent = {
                        DrawerMenuContent(onLogoutClick = {
                            coroutineScope.launch { scaffoldState.drawerState.close() }
                            logout()
                        })
                    },
                    floatingActionButton = {
                        if (isAdmin) {
                            FloatingActionButton(
                                onClick = {
                                    editingProduct = null
                                    selectedImageUri = null
                                    showEditDialog = true
                                },
                                backgroundColor = Color(0xFFDB4A0D)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Thêm", tint = Color.White)
                            }
                        }
                    },
                    backgroundColor = Color(0xFFF5F6FA)
                ) { paddingValues ->

                    // Danh sách sản phẩm
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentPadding = PaddingValues(bottom = 80.dp, top = 8.dp)
                    ) {
                        items(products) { product ->
                            // ĐÃ SỬA: Truyền chuẩn xác parameters vào ProductItem
                            ProductItem(
                                product = product,
                                isAdmin = isAdmin,
                                onEdit = {
                                    if (isAdmin) {
                                        editingProduct = product
                                        selectedImageUri = null
                                        showEditDialog = true
                                    } else {
                                        Toast.makeText(context, "Chỉ admin mới được sửa", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onDelete = {
                                    if (isAdmin) {
                                        productToDelete = product
                                    } else {
                                        Toast.makeText(context, "Chỉ admin mới được xóa", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        }
                    }
                }

                // 6. Dialog Thêm/Sửa Sản phẩm
                if (showEditDialog) {
                    ProductDialog(
                        product = editingProduct,
                        selectedImageUri = selectedImageUri,
                        onSelectImageClick = { pickImageLauncher.launch("image/*") },
                        onDismiss = {
                            showEditDialog = false
                            selectedImageUri = null
                        },
                        onSave = { name, category, priceStr ->
                            val price = priceStr.toDoubleOrNull() ?: 0.0

                            // Nén và chuyển ảnh sang Base64
                            val finalImageData = if (selectedImageUri != null) {
                                imageUriToBase64(selectedImageUri!!) ?: editingProduct?.imageUrl ?: ""
                            } else {
                                editingProduct?.imageUrl ?: ""
                            }

                            if (editingProduct == null) {
                                val newProduct = Product(
                                    name = name,
                                    category = category,
                                    price = price,
                                    imageUrl = finalImageData,
                                    createdAt = Timestamp.now()
                                )
                                viewModel.addProduct(newProduct, null) { success ->
                                    if (success) showEditDialog = false
                                }
                            } else {
                                val updatedProduct = editingProduct!!.copy(
                                    name = name,
                                    category = category,
                                    price = price,
                                    imageUrl = finalImageData
                                )
                                viewModel.updateProduct(updatedProduct, null) { success ->
                                    if (success) showEditDialog = false
                                }
                            }
                        }
                    )
                }

                // 7. Dialog Xác nhận Xóa
                if (productToDelete != null) {
                    AlertDialog(
                        onDismissRequest = { productToDelete = null },
                        title = { Text("Xóa sản phẩm", fontWeight = FontWeight.Bold) },
                        text = { Text("Bạn có chắc muốn xóa ${productToDelete?.name}?") },
                        confirmButton = {
                            TextButton(onClick = {
                                viewModel.deleteProduct(productToDelete!!) { success ->
                                    if (success) Toast.makeText(context, "Đã xóa", Toast.LENGTH_SHORT).show()
                                }
                                productToDelete = null
                            }) {
                                Text("Xóa", color = Color.Red)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { productToDelete = null }) {
                                Text("Hủy", color = Color.Black)
                            }
                        }
                    )
                }
            } else {
                // Hiển thị loading trong lúc check quyền Admin
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFDB4A0D))
                }
            }
        }
    }

    // Giao diện Menu Drawer (Thay cho NavigationView)
    @Composable
    private fun DrawerMenuContent(onLogoutClick: () -> Unit) {
        Column(modifier = Modifier.fillMaxSize().padding(top = 48.dp)) {
            Text(
                text = "Tùy chọn",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )
            Divider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLogoutClick() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Đăng xuất", fontSize = 16.sp, color = Color.Red, fontWeight = FontWeight.Medium)
            }
        }
    }

    private fun logout() {
        FirebaseManager.auth.signOut()
        navigateToLogin()
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    // Hàm chuyển đổi ảnh sang Base64 giữ nguyên logic cũ
    private fun imageUriToBase64(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val originalBitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
            if (originalBitmap == null) return null

            // Nén ảnh xuống 300x300 để không vượt quá giới hạn 1MB của Firestore
            val scaledBitmap = android.graphics.Bitmap.createScaledBitmap(originalBitmap, 300, 300, true)
            val byteArrayOutputStream = java.io.ByteArrayOutputStream()
            scaledBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 60, byteArrayOutputStream)
            val byteArray = byteArrayOutputStream.toByteArray()

            originalBitmap.recycle()
            scaledBitmap.recycle()

            android.util.Base64.encodeToString(byteArray, android.util.Base64.DEFAULT)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}