package fr.ralzareck.prismaticgallery.data.local.tags

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import fr.ralzareck.prismaticgallery.data.local.paint.Paint

@Entity(
    tableName = "paint_tags",
    primaryKeys = ["paintId", "tag"],
    foreignKeys = [ForeignKey(
        entity = Paint::class,
        parentColumns = ["id"],
        childColumns = ["paintId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("tag")]
)
data class PaintTag(
    val paintId: String,
    val tag: String
)
