package com.shopease.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.shopease.data.local.entity.ViewProdukKategori

@Dao
interface ViewProdukKategoriDao {

    @Query("SELECT * FROM view_produk_kategori")
    fun getAll(): List<ViewProdukKategori>
}
