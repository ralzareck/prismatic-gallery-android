package fr.ralzareck.prismaticgallery.data.local.paint

import androidx.room.Embedded

data class CatalogPaint(
    @Embedded val paint: Paint,
    val manufacturerName: String,
    val brandName: String
)
