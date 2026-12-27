package fr.ralzareck.prismaticgallery.data.local.paint

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "custom_paints")
data class CustomPaint(
    @PrimaryKey val id: Long = 0,
    val name: String,
    val brandId: Long? = null,
    val customManufacturer: String? = null,
    val customBrand: String? = null,
    val range: String = "",
    val type: String = "",
    val colorHex: String = "",
    val code: String? = null,
    val discontinued: Boolean = false,
    val metallic: Boolean = false,
    val notes : String = "",
    val quantityOwned: Int = 0
)
