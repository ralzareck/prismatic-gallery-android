package fr.ralzareck.prismaticgallery.ui.catalog

import fr.ralzareck.prismaticgallery.data.local.paint.types.PaintType

data class CatalogFilters(
    val brandId: String? = null,
    val rangeId: String? = null,
    val type: PaintType? = null,
    val metallic: Boolean? = null,
    val includeDiscontinued: Boolean = false,
    val query: String? = null
)
