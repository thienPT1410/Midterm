package com.example.productmanager.viewmodels

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.productmanager.models.Product
import com.example.productmanager.repositories.ProductRepository
import kotlinx.coroutines.launch

class ProductViewModel(private val repository: ProductRepository) : ViewModel() {

    val products: LiveData<List<Product>> get() = _products
    private val _products = MutableLiveData<List<Product>>()

    val isLoading = MutableLiveData(false)
    val message = MutableLiveData<String>()

    init {
        loadProducts()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            repository.getProducts().collect { list ->
                _products.postValue(list)
            }
        }
    }

    fun addProduct(product: Product, imageUri: Uri?, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            isLoading.postValue(true)
            val result = repository.addProduct(product, imageUri)
            isLoading.postValue(false)
            if (result.isSuccess) {
                message.postValue("Thêm sản phẩm thành công")
                onResult(true)
            } else {
                message.postValue("Lỗi: ${result.exceptionOrNull()?.message}")
                onResult(false)
            }
        }
    }

    fun updateProduct(product: Product, imageUri: Uri?, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            isLoading.postValue(true)
            val result = repository.updateProduct(product, imageUri)
            isLoading.postValue(false)
            if (result.isSuccess) {
                message.postValue("Cập nhật thành công")
                onResult(true)
            } else {
                message.postValue("Lỗi: ${result.exceptionOrNull()?.message}")
                onResult(false)
            }
        }
    }

    fun deleteProduct(product: Product, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            isLoading.postValue(true)
            val result = repository.deleteProduct(product.id, product.imageUrl)
            isLoading.postValue(false)
            if (result.isSuccess) {
                message.postValue("Xóa thành công")
                onResult(true)
            } else {
                message.postValue("Lỗi: ${result.exceptionOrNull()?.message}")
                onResult(false)
            }
        }
    }
}