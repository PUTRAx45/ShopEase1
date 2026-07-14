package com.kampus.ecommerce.ui.product

import com.kampus.ecommerce.data.model.Product  // ← fix package

interface ProductContract {

    interface View {
        fun showLoading()
        fun hideLoading()
        fun onProductsLoaded(products: List<Product>)
        fun onError(message: String)
    }

    interface Presenter {
        fun loadProducts()
        fun onDestroy()
    }
}