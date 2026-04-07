package com.example.productmanager.repositories

import android.net.Uri
import com.example.productmanager.firebase.FirebaseManager
import com.example.productmanager.models.Product
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ProductRepository {

    // 1. Lấy danh sách sản phẩm realtime (Đã thêm xử lý lỗi Quyền truy cập)
    fun getProducts(): Flow<List<Product>> = callbackFlow {
        val listener = FirebaseManager.productsCollection
            .orderBy("createdAt")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Nếu lỗi do mất quyền truy cập (thường xảy ra ngay khi nhấn Logout)
                    // Chúng ta chỉ cần đóng listener lại thay vì để App bị Crash
                    if (error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                        close()
                        return@addSnapshotListener
                    }
                    close(error)
                    return@addSnapshotListener
                }

                val products = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject<Product>()?.copy(id = doc.id)
                } ?: emptyList()
                trySend(products)
            }
        // Khi không dùng nữa (hoặc app đóng), gỡ bỏ listener để tiết kiệm tài nguyên
        awaitClose { listener.remove() }
    }

    // 2. Thêm sản phẩm (imageUrl chứa chuỗi Base64)
    suspend fun addProduct(product: Product, imageUri: Uri?): Result<String> {
        return try {
            val docRef = FirebaseManager.productsCollection.document()
            val productWithId = product.copy(id = docRef.id)
            docRef.set(productWithId).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 3. Cập nhật sản phẩm
    suspend fun updateProduct(product: Product, newImageUri: Uri?): Result<Unit> {
        return try {
            FirebaseManager.productsCollection.document(product.id).set(product).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 4. Xóa sản phẩm
    suspend fun deleteProduct(productId: String, imageUrl: String): Result<Unit> {
        return try {
            FirebaseManager.productsCollection.document(productId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}