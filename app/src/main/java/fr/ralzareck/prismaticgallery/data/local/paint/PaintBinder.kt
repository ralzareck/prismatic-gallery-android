package fr.ralzareck.prismaticgallery.data.local.paint

enum class PaintBinder(var value: String) {
    ACRYLIC("acrylic"),
    LACQUER("lacquer"),
    ALCOHOL("alcohol"),
    ENAMEL("enamel"),
    OIL("oil"),
    OTHER("other");

    companion object {
        private val map = PaintBinder.entries.associateBy { it.value }
        infix fun from(value: String): PaintBinder {
            return map[value.lowercase()] ?: OTHER
        }
    }
}