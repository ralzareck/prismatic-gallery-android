package fr.ralzareck.prismaticgallery.data.local.brand

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface BrandDao {
    @Insert
    suspend fun insertAll(items: List<Brand>)

    @Query("SELECT * FROM brands") fun getAll(): List<Brand>

    @Query("""
        SELECT b.id AS id, b.name AS name, m.name AS manufacturerName
        FROM brands b JOIN manufacturers m ON m.id = b.manufacturerId
    """
    )
    fun getAllWithManufacturer(): List<CatalogBrandItem>
}