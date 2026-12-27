package fr.ralzareck.prismaticgallery.data.local.paint

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import fr.ralzareck.prismaticgallery.data.local.brand.Brand

@Entity(
    tableName = "paints",
    foreignKeys = [ForeignKey(
        entity = Brand::class,
        parentColumns = ["id"],
        childColumns = ["brandId"]
    )],
    indices = [Index("brandId")]
)
data class Paint(
    /** */
    @PrimaryKey val id: String,
    /** */
    val name: String,
    /** */
    val brandId: String,
    /** */
    val range: String,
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
