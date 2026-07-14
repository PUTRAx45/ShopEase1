package com.kampus.ecommerce.data.model

import com.google.gson.annotations.SerializedName

data class ProductResponse(
    @SerializedName("products")
    val products: List<Product>,
    @SerializedName("total")
    val total: Int,
    @SerializedName("skip")
    val skip: Int,
    @SerializedName("limit")
    val limit: Int
)

data class Product(
    @SerializedName("id")
    val id: Int, @SerializedName("title")
    val title: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("price")
    val price: Double,
    @SerializedName("discountPercentage")
    val discountPercentage: Double,
    @SerializedName("rating")
    val rating: Double,
    @SerializedName("stock")
    val stock: Int,
    @SerializedName("brand")
    val brand: String,
    @SerializedName("category")
    val category: String,
    @SerializedName("thumbnail")
    val thumbnail: String,
    @SerializedName("images")
    val images: List<String>
) {
    fun getDiscountedPrice(): Double {
        return price * (1 - discountPercentage / 100)
    }

    fun getFormattedPrice(): String {
        return "Rp ${String.format("%,.0f", getDiscountedPrice() * 15000)}"
    }

    fun getFormattedOriginalPrice(): String {
        return "Rp ${String.format("%,.0f", price * 15000)}"
    }

    fun hasDiscount(): Boolean = discountPercentage > 0
}

data class LoginResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("username")
    val username: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("firstName")
    val firstName: String,
    @SerializedName("lastName")
    val lastName: String,
    @SerializedName("gender")
    val gender: String,
    @SerializedName("image")
    val image: String,
    @SerializedName("accessToken")
    val accessToken: String,
    @SerializedName("refreshToken")
    val refreshToken: String
)
