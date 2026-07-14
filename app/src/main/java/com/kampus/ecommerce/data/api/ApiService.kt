package com.kampus.ecommerce.data.api

import com.kampus.ecommerce.data.model.LoginRequest
import com.kampus.ecommerce.data.model.LoginResponse
import com.kampus.ecommerce.data.model.Product
import com.kampus.ecommerce.data.model.ProductResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ===== AUTH =====
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/refresh")
    suspend fun refreshToken(
        @Body body: Map<String, String>
    ): Response<LoginResponse>

    // ===== PRODUCTS =====
    @GET("products")
    suspend fun getProducts(
        @Query("limit") limit: Int = 30,
        @Query("skip") skip: Int = 0
    ): Response<ProductResponse>

    @GET("products/{id}")
    suspend fun getProductById(
        @Path("id") id: Int
    ): Response<Product>

    @GET("products/search")
    suspend fun searchProducts(
        @Query("q") query: String,
        @Query("limit") limit: Int = 30
    ): Response<ProductResponse>

    @GET("products/category/{category}")
    suspend fun getProductsByCategory(
        @Path("category") category: String
    ): Response<ProductResponse>

    @GET("products/categories")
    suspend fun getCategories(): Response<List<String>>
}