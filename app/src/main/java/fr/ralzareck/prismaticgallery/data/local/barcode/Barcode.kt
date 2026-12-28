package fr.ralzareck.prismaticgallery.data.local.barcode

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import fr.ralzareck.prismaticgallery.data.local.paint.Paint

@Entity(
    tableName = "barcodes",
    foreignKeys = [ForeignKey(
        entity = Paint::class,
        parentColumns = ["id"],
        childColumns = ["paintId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("paintId")]
)
data class Barcode(
    @PrimaryKey val value: String,
    val paintId: String
)
