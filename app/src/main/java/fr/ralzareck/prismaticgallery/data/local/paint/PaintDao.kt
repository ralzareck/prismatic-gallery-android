package fr.ralzareck.prismaticgallery.data.local.paint

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PaintDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(paint: Paint)

    @Update
    suspend fun update(paint: Paint)

    @Delete
    suspend fun delete(paint: Paint)

    @Query("SELECT COUNT(*) FROM paints")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<Paint>)

    @Query(
        """
        SELECT 
            p.*, 
            m.name AS manufacturerName, 
            b.name AS brandName
        FROM paints p
        JOIN brands b ON b.id = p.brandId
        JOIN manufacturers m ON m.id = b.manufacturerId
        WHERE (:manufacturerId IS NULL OR b.manufacturerId = :manufacturerId)
          AND (:brandId IS NULL OR p.brandId = :brandId)
          AND (:range IS NULL OR p.`range` = :range)
          AND (:type IS NULL OR p.type = :type)
          AND (:metallic IS NULL OR p.metallic = :metallic)
          AND (:includeDiscontinued = 1 OR p.discontinued = 0)
        ORDER BY m.name, b.name, p.name
    """
    )
    fun filterCatalog(
        manufacturerId: Long?,
        brandId: Long?,
        range: String?,
        type: PaintType?,
        metallic: Boolean?,
        includeDiscontinued: Boolean
    ): Flow<List<CatalogPaint>>

    @Query(
        """
        SELECT 
            p.*, 
            m.name AS manufacturerName, 
            b.name AS brandName
        FROM paints p
        JOIN brands b ON b.id = p.brandId
        JOIN manufacturers m ON m.id = b.manufacturerId
        WHERE p.quantityOwned > 0
        ORDER BY p.name
    """
    )
    fun getOwned(): Flow<List<CatalogPaint>>

    @Query("SELECT DISTINCT `range` FROM paints ORDER BY `range`")
    fun getRanges(): Flow<List<String>>

    @Query("SELECT DISTINCT type FROM paints ORDER BY type")
    fun getTypes(): Flow<List<PaintType>>
}
