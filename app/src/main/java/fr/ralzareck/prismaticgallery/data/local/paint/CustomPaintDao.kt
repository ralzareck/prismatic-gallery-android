package fr.ralzareck.prismaticgallery.data.local.paint

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomPaintDao {
    @Insert
    suspend fun insert(paint: CustomPaint)

    @Update
    suspend fun update(paint: CustomPaint)

    @Delete
    suspend fun delete(paint: CustomPaint)

    @Query("SELECT COUNT(*) FROM custom_paints")
    suspend fun count(): Int

    @Query("""
        SELECT p.*
        FROM custom_paints p
        WHERE (:brandId IS NULL OR p.brandId = :brandId)
          AND (:range IS NULL OR p.`range` = :range)
          AND (:type IS NULL OR p.type = :type)
          AND (:metallic IS NULL OR p.metallic = :metallic)
          AND (:includeDiscontinued = 1 OR p.discontinued = 0)
        ORDER BY p.customManufacturer, p.customBrand, p.name
    """)
    fun filterCatalog(
        brandId: Long?,
        range: String?,
        type: String?,
        metallic: Boolean?,
        includeDiscontinued: Boolean
    ): Flow<List<CatalogPaint>>

    @Query("""
        SELECT p.*
        FROM custom_paints p
        WHERE p.quantityOwned > 0
        ORDER BY name
    """)
    fun getOwned(): Flow<List<CustomPaint>>
}