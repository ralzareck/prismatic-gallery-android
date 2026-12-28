package fr.ralzareck.prismaticgallery.data.local.paint

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface OwnedPaintDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(paint: OwnedPaint)

    @Query("DELETE FROM owned_paint WHERE id = :paintId")
    suspend fun delete(paintId: String)

    @Query("UPDATE owned_paint SET quantity = quantity + 1 WHERE id = :paintId")
    suspend fun incrementQuantity(paintId: String)

    @Query("UPDATE owned_paint SET quantity = quantity - 1 WHERE id = :paintId AND quantity > 1")
    suspend fun decrementQuantity(paintId: String)

    @Transaction
    suspend fun addToCollection(paintId: String) {
        insert(OwnedPaint(paintId, 0))
        incrementQuantity(paintId)
    }

    @Query("SELECT COUNT(*) FROM owned_paint")
    suspend fun count(): Int

    @Query("""
        SELECT
            p.*, 
            b.name AS brandName, 
            r.name AS rangeName,
            op.quantity AS quantity
        FROM owned_paint op
        JOIN paints p ON op.id = p.id
        JOIN ranges r ON r.id = p.rangeId
        JOIN brands b ON b.id = r.brandId
        ORDER BY p.name
    """)
    fun getOwned(): Flow<List<CatalogPaint>>
}