package fr.ralzareck.prismaticgallery.data.local.paint

enum class PaintFormat(var value: String) {
    BRUSH("brush"),
    AIRBRUSH("airbrush"),
    SPRAY("spray"),
    OTHER("other");

    companion object {
        private val map = PaintFormat.entries.associateBy { it.value }
        infix fun from(value: String): PaintFormat {
            return map[value.lowercase()] ?: OTHER
        }
    }
}