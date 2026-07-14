package com.kampus.ecommerce.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kampus.ecommerce.repository.ProductRepository
import com.kampus.ecommerce.repository.Result
import com.kampus.ecommerce.data.model.LoginResponse
import kotlinx.coroutines.launch

class LoginViewModel(private val repository: ProductRepository) : ViewModel() {

    private val _loginResult = MutableLiveData<Result<LoginResponse>>()
    val loginResult: LiveData<Result<LoginResponse>> = _loginResult

    fun login(username: String, password: String) {
        _loginResult.value = Result.Loading
        viewModelScope.launch {
            _loginResult.value = repository.login(username, password)
        }
    }
}
