package fr.ralzareck.prismaticgallery.data.local.paint

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import fr.ralzareck.prismaticgallery.data.local.paint.types.PaintType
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
            r.name AS rangeName, 
            b.name AS brandName
        FROM paints p
        JOIN ranges r ON r.id = p.rangeId
        JOIN brands b ON b.id = r.brandId
        WHERE (:brandId IS NULL OR r.brandId = :brandId)
          AND (:rangeId IS NULL OR p.rangeId = :rangeId)
          AND (:type IS NULL OR p.type = :type)
          AND (:metallic IS NULL OR p.metallic = :metallic)
          AND (:includeDiscontinued = 1 OR p.discontinued = 0)
        ORDER BY b.name, r.name, p.name
    """
    )
    fun filterCatalog(
        brandId: String?,
        rangeId: String?,
        type: PaintType?,
        metallic: Boolean?,
        includeDiscontinued: Boolean
    ): Flow<List<CatalogPaint>>

    @Query(
        """
        SELECT 
            p.*, 
            b.name AS brandName, 
            r.name AS rangeName
        FROM paints p
        JOIN ranges r ON r.id = p.rangeId
        JOIN brands b ON b.id = r.brandId
        WHERE p.quantityOwned > 0
        ORDER BY p.name
    """
    )
    fun getOwned(): Flow<List<CatalogPaint>>

    @Query(
    """
        SELECT 
            DISTINCT r.name
        FROM paints p
        LEFT JOIN ranges r ON r.id = p.rangeId
        ORDER BY r.name
    """)
    fun getRanges(): Flow<List<String>>

    @Query("SELECT DISTINCT type FROM paints ORDER BY type")
    fun getTypes(): Flow<List<PaintType>>
}
