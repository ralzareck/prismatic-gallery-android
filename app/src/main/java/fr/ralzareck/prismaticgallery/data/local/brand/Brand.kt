package fr.ralzareck.prismaticgallery.data.local.brand

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "brands")
class Brand(
    /** Brand's unique identifier */
    @PrimaryKey val id: String,
    /** Brand's name */
    val name: String,
    /** Brand's manufacturer name */
    val manufacturer: String,
    /** Country of origin */
    val country: String,
    /** Website link */
    val link: String,
    /** Is the Brand discontinued ? */
    val discontinued: Boolean? = null,
    /** Additional notes or description */
    val note: String? = null
) {
    override fun toString(): String {
        return "Brand [" +
                "id=${this.id} " +
                "name=${this.name} " +
                "manufacturer=${this.manufacturer} " +
                "country=${this.country} " +
                "link=${this.link} " +
                if (this.discontinued != null) "discontinued=${this.discontinued} " else "" +
                if (this.note != null) "note=${this.note} " else "" +
                "]"
    }
}
