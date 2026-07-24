package com.shopease.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "produk")
data class Produk(
    @PrimaryKey(autoGenerate = true)
    val idProduk: Int = 0,
    val namaProduk: String,
    val idKategori: Int,
    val harga: Double,
    val stok: Int
)
