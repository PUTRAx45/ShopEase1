package com.shopease.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class TransaksiDao {

    @Transaction
    open fun prosesCheckout(idProduk: Int, jumlah: Int, hargaSatuan: Double) {
        kurangiStok(idProduk, jumlah)
        catatTransaksi(idProduk, jumlah, hargaSatuan * jumlah)
    }

    @Query("UPDATE produk SET stok = stok - :jumlah WHERE idProduk = :idProduk")
    abstract fun kurangiStok(idProduk: Int, jumlah: Int)

    @Query("INSERT INTO transaksi (idProduk, jumlah, total) VALUES (:idProduk, :jumlah, :total)")
    abstract fun catatTransaksi(idProduk: Int, jumlah: Int, total: Double)
}
