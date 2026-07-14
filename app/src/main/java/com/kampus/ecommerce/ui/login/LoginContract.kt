package com.kampus.ecommerce.ui.login

interface LoginContract {

    interface View {
        fun showLoading()
        fun hideLoading()
        fun onLoginSuccess(token: String)
        fun onLoginError(message: String)
    }

    interface Presenter {
        fun doLogin(username: String, pass: String)
        fun onDestroy() // Mencegah memory leak saat Activity dihancurkan
    }
}
