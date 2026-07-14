package com.kampus.ecommerce.repository

import com.kampus.ecommerce.data.model.Product
import com.kampus.ecommerce.data.local.CartDao
import com.kampus.ecommerce.data.local.CartEntity
import kotlinx.coroutines.flow.Flow

class CartRepository(private val cartDao: CartDao) {

    val allCartItems: Flow<List<CartEntity>> = cartDao.getAllCartItems()
    val cartItemCount: Flow<Int> = cartDao.getCartItemCount()
    val totalPrice: Flow<Double?> = cartDao.getTotalPrice()
    val totalQuantity: Flow<Int?> = cartDao.getTotalQuantity()

    suspend fun addToCart(product: Product) {
        val existingItem = cartDao.getCartItemById(product.id)
        if (existingItem != null) {
            cartDao.updateCartItem(existingItem.copy(quantity = existingItem.quantity + 1))
        } else {
            val cartItem = CartEntity(
                productId = product.id,
                productName = product.title,
                productImage = product.thumbnail,
                price = product.getDiscountedPrice()
            )
            cartDao.insertCartItem(cartItem)
        }
    }

    suspend fun increaseQuantity(item: CartEntity) {
        cartDao.updateCartItem(item.copy(quantity = item.quantity + 1))
    }

    suspend fun decreaseQuantity(item: CartEntity) {
        if (item.quantity > 1) {
            cartDao.updateCartItem(item.copy(quantity = item.quantity - 1))
        } else {
            cartDao.deleteCartItem(item)
        }
    }

    suspend fun removeFromCart(item: CartEntity) {
        cartDao.deleteCartItem(item)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    suspend fun isInCart(productId: Int): Boolean {
        return cartDao.getCartItemById(productId) != null
    }
}