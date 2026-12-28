package fr.ralzareck.prismaticgallery.data.local.paint

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "owned_paint",
    foreignKeys = [ForeignKey(
        entity = Paint::class,
        parentColumns = ["id"],
        childColumns = ["id"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class OwnedPaint(
    /** */
    @PrimaryKey val id: String,
    /** */
    val quantity: Int = 0
)