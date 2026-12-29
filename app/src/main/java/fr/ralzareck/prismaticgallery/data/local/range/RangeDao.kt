package fr.ralzareck.prismaticgallery.data.local.range

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface RangeDao {
    @Insert
    suspend fun insertAll(items: List<Range>)

    @Update
    suspend fun updateAll(items: List<Range>)

    @Delete
    suspend fun deleteAll(items: List<Range>)

    @Query("SELECT * FROM ranges") suspend fun getAll(): List<Range>

    /*
    @Query("""
        SELECT r.id AS id, r.name AS name, b.name AS brandName
        FROM ranges r JOIN brands b ON b.id = r.brandId
    """)
    fun getAllWithBrand(): List<CatalogRangeItem>
    */
}
