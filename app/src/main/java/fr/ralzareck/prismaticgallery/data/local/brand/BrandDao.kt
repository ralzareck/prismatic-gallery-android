package fr.ralzareck.prismaticgallery.data.local.brand

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface BrandDao {
    @Insert
    suspend fun insertAll(items: List<Brand>)

    @Query("SELECT * FROM brands")
    suspend fun getAll(): List<Brand>

    @Query("SELECT * FROM brands WHERE id == :brandId")
    fun get(brandId: Long?): Brand

    @Query("SELECT COUNT(*) FROM brands")
    suspend fun count(): Int
}