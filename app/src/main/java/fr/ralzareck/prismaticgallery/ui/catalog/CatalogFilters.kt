package fr.ralzareck.prismaticgallery.ui.catalog

import fr.ralzareck.prismaticgallery.data.local.paint.PaintType

data class CatalogFilters(
    val range: String? = null,
    val type: PaintType? = null,
    val metallic: Boolean? = null,
    val includeDiscontinued: Boolean = false
)
