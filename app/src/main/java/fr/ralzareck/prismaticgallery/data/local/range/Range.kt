package fr.ralzareck.prismaticgallery.data.local.range

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import fr.ralzareck.prismaticgallery.data.local.brand.Brand
import fr.ralzareck.prismaticgallery.data.local.paint.types.PaintBinder
import fr.ralzareck.prismaticgallery.data.local.paint.types.PaintFormat
import fr.ralzareck.prismaticgallery.data.local.paint.types.PaintType

@Entity(
    tableName = "ranges",
    foreignKeys = [ForeignKey(
        entity = Brand::class,
        parentColumns = ["id"],
        childColumns = ["brandId"]
    )],
    indices = [Index("brandId")]
)
data class Range(
    /** Range's unique identifier */
    @PrimaryKey val id: String,
    /** Range's name */
    val name: String,
    /** ID of the Brand associated to the range */
    val brandId: String,
    /** Paint format of the range */
    val format: PaintFormat,
    /** Paint binder of the range */
    val binder: PaintBinder,
    /** Default paint type of the range */
    val defaultType: PaintType,
    /** Is the range discontinued ? */
    val discontinued: Boolean? = null,
    /** Is the range only metallic paint ? */
    val metallic: Boolean? = null,
    /** Additional notes */
    val note: String? = null
) {
    override fun toString(): String {
        return "Range [" +
                "id=${this.id} " +
                "name=${this.name} " +
                "brandId=${this.brandId} " +
                "format=${this.format.value} " +
                "binder=${this.binder.value} " +
                "defaultType=${this.defaultType.value} " +
                if (this.discontinued != null) "discontinued=${this.discontinued} " else "" +
                if (this.metallic != null) "metallic=${this.metallic} " else "" +
                if (this.note != null) "note=${this.note} " else "" +
                "]"
    }
}
