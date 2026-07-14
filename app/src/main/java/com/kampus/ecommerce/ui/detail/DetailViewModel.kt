package com.kampus.ecommerce.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.kampus.ecommerce.data.api.RetrofitClient
import com.kampus.ecommerce.data.local.AppDatabase
import com.kampus.ecommerce.data.local.CartEntity
import com.kampus.ecommerce.data.model.Product
import com.kampus.ecommerce.repository.CartRepository
import com.kampus.ecommerce.repository.ProductRepository
import com.kampus.ecommerce.repository.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailViewModel(application: Application) : AndroidViewModel(application) {

    private val productRepository = ProductRepository(RetrofitClient.apiService)
    private val cartRepository: CartRepository

    private val _product = MutableLiveData<Product?>()
    val product: LiveData<Product?> = _product

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _addToCartResult = MutableLiveData<Boolean>()
    val addToCartResult: LiveData<Boolean> = _addToCartResult

    init {
        val cartDao = AppDatabase.getDatabase(application).cartDao()
        cartRepository = CartRepository(cartDao)
    }

    fun loadProduct(productId: Int) {
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            when (val result = withContext(Dispatchers.IO) {
                productRepository.getProductById(productId)
            }) {
                is Result.Success -> {
                    _product.value = result.data
                }
                is Result.Error -> {
                    _errorMessage.value = result.message
                }
                is Result.Loading -> {}
            }
            _isLoading.value = false
        }
    }

    fun addToCart(product: Product) {
        viewModelScope.launch(Dispatchers.IO) {
            cartRepository.addToCart(product)
            withContext(Dispatchers.Main) {
                _addToCartResult.value = true
            }
        }
    }
}
