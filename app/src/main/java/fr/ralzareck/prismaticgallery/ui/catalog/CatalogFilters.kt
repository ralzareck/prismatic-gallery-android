package fr.ralzareck.prismaticgallery.ui.catalog

data class CatalogFilters(
    val range: String? = null,
    val type: String? = null,
    val metallic: Boolean? = null,
    val includeDiscontinued: Boolean = false
)
