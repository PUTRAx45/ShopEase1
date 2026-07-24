package com.shopease.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.shopease.data.local.entity.Kategori

@Dao
interface KategoriDao {

    @Query("INSERT INTO kategori (namaKategori) VALUES (:namaKategori)")
    fun insertKategori(namaKategori: String): Long

    @Query("DELETE FROM kategori WHERE idKategori = :idKategori")
    fun hapusKategori(idKategori: Int)

    @Query("SELECT * FROM kategori")
    fun getAllKategori(): List<Kategori>
}
