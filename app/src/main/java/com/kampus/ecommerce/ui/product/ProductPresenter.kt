package com.kampus.ecommerce.ui.product

import com.kampus.ecommerce.data.api.RetrofitClient
import com.kampus.ecommerce.repository.ProductRepository
import com.kampus.ecommerce.repository.Result
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ProductPresenter(
    private var view: ProductContract.View?
) : ProductContract.Presenter {

    private val repository = ProductRepository(RetrofitClient.apiService)
    private val job = Job()
    private val scope = CoroutineScope(Dispatchers.Main + job)

    override fun loadProducts() {
        view?.showLoading()

        scope.launch {
            when (val result = repository.getProducts()) {
                is Result.Success -> {
                    view?.hideLoading()
                    view?.onProductsLoaded(result.data.products)
                }
                is Result.Error -> {
                    view?.hideLoading()
                    view?.onError(result.message)
                }
                is Result.Loading -> {}
            }
        }
    }

    override fun onDestroy() {
        job.cancel()
        view = null
    }
}