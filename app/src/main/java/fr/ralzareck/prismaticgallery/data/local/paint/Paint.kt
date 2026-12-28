package fr.ralzareck.prismaticgallery.data.local.paint

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import fr.ralzareck.prismaticgallery.data.local.paint.types.PaintType
import fr.ralzareck.prismaticgallery.data.local.range.Range

@Entity(
    tableName = "paints",
    foreignKeys = [ForeignKey(
        entity = Range::class,
        parentColumns = ["id"],
        childColumns = ["rangeId"]
    )],
    indices = [Index("rangeId")]
)
data class Paint(
    /** */
    @PrimaryKey val id: String,
    /** */
    val name: String,
    /** */
    val rangeId: String,
    /** */
    val type: PaintType,
    /** */
    val colorHex: String,
    /** */
    val code: String? = null,
    /** */
    val discontinued: Boolean = false,
    /** */
    val metallic: Boolean = false,
    /** */
    val notes : String = "",
    /** */
    val quantityOwned: Int = 0
)
