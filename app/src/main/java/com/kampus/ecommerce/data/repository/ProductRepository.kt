package com.kampus.ecommerce.repository

import com.kampus.ecommerce.data.api.ApiService
import com.kampus.ecommerce.data.model.LoginRequest
import com.kampus.ecommerce.data.model.Product
import com.kampus.ecommerce.data.model.ProductResponse
import com.kampus.ecommerce.data.model.LoginResponse

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

class ProductRepository(private val apiService: ApiService) {

    // ===== AUTH =====
    suspend fun login(username: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(username, password))
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Login gagal: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Gagal terhubung: ${e.localizedMessage}")
        }
    }

    // ===== PRODUCTS =====
    suspend fun getProducts(limit: Int = 30, skip: Int = 0): Result<ProductResponse> {
        return try {
            val response = apiService.getProducts(limit, skip)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Gagal memuat produk: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Gagal terhubung: ${e.localizedMessage}")
        }
    }

    suspend fun getProductById(id: Int): Result<Product> {
        return try {
            val response = apiService.getProductById(id)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Produk tidak ditemukan")
            }
        } catch (e: Exception) {
            Result.Error("Gagal terhubung: ${e.localizedMessage}")
        }
    }

    suspend fun searchProducts(query: String): Result<ProductResponse> {
        return try {
            val response = apiService.searchProducts(query)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Gagal mencari produk: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Gagal terhubung: ${e.localizedMessage}")
        }
    }

    suspend fun getCategories(): Result<List<String>> {
        return try {
            val response = apiService.getCategories()
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Gagal memuat kategori")
            }
        } catch (e: Exception) {
            Result.Error("Gagal terhubung: ${e.localizedMessage}")
        }
    }
}