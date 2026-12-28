package fr.ralzareck.prismaticgallery.data.local.barcode

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.ralzareck.prismaticgallery.data.local.paint.Paint

@Dao
interface BarcodeDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<Barcode>)

    @Query("""SELECT p.* FROM paints p
        JOIN barcodes b ON b.paintId = p.id
        WHERE b.value = :barcode""")
    suspend fun findByBarcode(barcode: String): Paint?

    @Query("SELECT value FROM barcodes WHERE paintId = :paintId")
    suspend fun getValuesForPaint(paintId: String): List<String>
}
