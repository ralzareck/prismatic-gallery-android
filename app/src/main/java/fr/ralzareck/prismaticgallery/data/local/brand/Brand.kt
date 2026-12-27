package fr.ralzareck.prismaticgallery.data.local.brand

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import fr.ralzareck.prismaticgallery.data.local.manufacturer.Manufacturer

@Entity(
    tableName = "brands",
    foreignKeys = [ForeignKey(
        entity = Manufacturer::class,
        parentColumns = ["id"],
        childColumns = ["manufacturerId"]
    )],
    indices = [Index("manufacturerId")]
)
data class Brand(
    /** Brand's unique identifier */
    @PrimaryKey val id: String,
    /** Brand's name */
    val name: String,
    /** ID of the Manufacturer associated to the brand */
    val manufacturerId: String
)
