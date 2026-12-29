package fr.ralzareck.prismaticgallery.data.local.tags

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.ralzareck.prismaticgallery.data.local.paint.Paint
import kotlinx.coroutines.flow.Flow

@Dao
interface PaintTagDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<PaintTag>)

    @Delete
    suspend fun deleteAll(items: List<PaintTag>)

    @Query("SELECT * FROM paint_tags")
    suspend fun getAll(): List<PaintTag>

    @Query("""SELECT p.* FROM paints p
        JOIN paint_tags pt ON pt.paintId = p.id
        WHERE pt.tag = :tag""")
    fun findByTag(tag: String): Flow<List<Paint>>
}
