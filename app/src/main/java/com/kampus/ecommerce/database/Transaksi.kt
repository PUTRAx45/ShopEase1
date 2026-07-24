package com.shopease.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transaksi")
data class Transaksi(
    @PrimaryKey(autoGenerate = true)
    val idTransaksi: Int = 0,
    val idProduk: Int,
    val jumlah: Int,
    val total: Double
)
