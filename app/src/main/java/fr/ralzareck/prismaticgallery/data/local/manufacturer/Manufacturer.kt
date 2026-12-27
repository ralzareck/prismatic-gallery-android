package fr.ralzareck.prismaticgallery.data.local.manufacturer

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "manufacturers")
class Manufacturer(
    /** Manufacturer's unique identifier */
    @PrimaryKey val id: String,
    /** Manufacturer's name */
    val name: String,
    /** Country of origin */
    val country: String = "",
    /** Website link */
    val link: String = "",
    /** Additional notes or description */
    val description: String = ""
)
