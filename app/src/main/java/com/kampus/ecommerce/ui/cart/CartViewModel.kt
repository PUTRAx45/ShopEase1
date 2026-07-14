package com.kampus.ecommerce.ui.cart

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData          // ← tambah ini
import androidx.lifecycle.viewModelScope
import com.kampus.ecommerce.data.local.AppDatabase
import com.kampus.ecommerce.data.local.CartEntity
import com.kampus.ecommerce.repository.CartRepository  // ← perbaiki package
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CartViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CartRepository
    val cartItems: LiveData<List<CartEntity>>

    init {
        val cartDao = AppDatabase.getDatabase(application).cartDao()
        repository = CartRepository(cartDao)
        cartItems = repository.allCartItems.asLiveData()  // ← Flow → LiveData
    }

    fun increaseQuantity(item: CartEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.increaseQuantity(item)
        }
    }

    fun decreaseQuantity(item: CartEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.decreaseQuantity(item)
        }
    }

    fun removeFromCart(item: CartEntity) {       // ← terima CartEntity, bukan Int
        viewModelScope.launch(Dispatchers.IO) {
            repository.removeFromCart(item)
        }
    }

    fun clearCart() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearCart()
        }
    }
}