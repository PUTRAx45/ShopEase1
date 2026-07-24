package com.shopease.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.shopease.data.local.dao.KategoriDao
import com.shopease.data.local.dao.ProdukDao
import com.shopease.data.local.dao.TransaksiDao
import com.shopease.data.local.dao.ViewProdukKategoriDao
import com.shopease.data.local.entity.Kategori
import com.shopease.data.local.entity.Produk
import com.shopease.data.local.entity.Transaksi
import com.shopease.data.local.entity.ViewProdukKategori

@Database(
    entities = [Kategori::class, Produk::class, Transaksi::class],
    views = [ViewProdukKategori::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun kategoriDao(): KategoriDao
    abstract fun produkDao(): ProdukDao
    abstract fun transaksiDao(): TransaksiDao
    abstract fun viewProdukKategoriDao(): ViewProdukKategoriDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val callback = object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                db.execSQL(
                    """
                    CREATE TRIGGER update_stok_after_insert
                    AFTER INSERT ON transaksi
                    BEGIN
                        UPDATE produk
                        SET stok = stok - NEW.jumlah
                        WHERE idProduk = NEW.idProduk;
                    END;
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shopease_db"
                )
                    .addCallback(callback)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
