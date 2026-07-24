package com.shopease.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.shopease.data.local.entity.Produk
import com.shopease.data.local.entity.ViewProdukKategori

@Dao
interface ProdukDao {

    @Query("UPDATE produk SET stok = stok - :jumlah WHERE idProduk = :idProduk")
    fun kurangiStok(idProduk: Int, jumlah: Int)

    @Query("SELECT * FROM produk WHERE idKategori = :idKategori")
    fun getProdukByKategori(idKategori: Int): List<Produk>

    @Query("""
        SELECT produk.idProduk, produk.namaProduk, produk.harga, produk.stok, kategori.namaKategori
        FROM produk
        INNER JOIN kategori ON produk.idKategori = kategori.idKategori
    """)
    fun getProdukLengkap(): List<ViewProdukKategori>

    @Query("SELECT COUNT(*) FROM produk WHERE idKategori = :idKategori")
    fun jumlahProdukPerKategori(idKategori: Int): Int

    @Query("SELECT SUM(stok) FROM produk")
    fun totalStokKeseluruhan(): Int
}
