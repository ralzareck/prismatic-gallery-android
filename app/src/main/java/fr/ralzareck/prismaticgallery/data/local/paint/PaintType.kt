package fr.ralzareck.prismaticgallery.data.local.paint

enum class PaintType(var value: String) {
    PRIMER("primer"),
    OPAQUE("opaque"),
    CONTRAST("contrast"),
    WASH("wash"),
    VARNISH("varnish"),
    TECHNICAL("technical"),
    OTHER("other");

    companion object {
        private val map = PaintType.entries.associateBy { it.value }
        infix fun from(value: String): PaintType {
            return map[value.lowercase()] ?: OTHER
        }
    }
}
