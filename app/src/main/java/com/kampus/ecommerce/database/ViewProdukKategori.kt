package com.shopease.data.local.entity

import androidx.room.DatabaseView

@DatabaseView(
    viewName = "view_produk_kategori",
    value = """
        SELECT produk.idProduk, produk.namaProduk, produk.harga, produk.stok, kategori.namaKategori
        FROM produk
        INNER JOIN kategori ON produk.idKategori = kategori.idKategori
    """
)
data class ViewProdukKategori(
    val idProduk: Int,
    val namaProduk: String,
    val harga: Double,
    val stok: Int,
    val namaKategori: String
)
