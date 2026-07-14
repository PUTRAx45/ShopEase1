package com.kampus.ecommerce.ui.login

import com.kampus.ecommerce.data.api.RetrofitClient
import com.kampus.ecommerce.repository.ProductRepository
import com.kampus.ecommerce.repository.Result
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class LoginPresenter(
    private var view: LoginContract.View?
) : LoginContract.Presenter {

    private val repository = ProductRepository(RetrofitClient.apiService)
    private val job = Job()
    private val scope = CoroutineScope(Dispatchers.Main + job)

    override fun doLogin(username: String, pass: String) {
        if (username.isEmpty() || pass.isEmpty()) {
            view?.onLoginError("Username dan Password tidak boleh kosong!")
            return
        }

        view?.showLoading()

        scope.launch {
            when (val result = repository.login(username, pass)) {
                is Result.Success -> {
                    view?.hideLoading()
                    view?.onLoginSuccess(result.data.accessToken)
                }
                is Result.Error -> {
                    view?.hideLoading()
                    view?.onLoginError(result.message)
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