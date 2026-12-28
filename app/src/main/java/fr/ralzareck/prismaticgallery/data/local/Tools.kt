package fr.ralzareck.prismaticgallery.data.local

import org.json.JSONArray

/**
 * Format a given string as a valid ID or ID part:
 * - Transform string to lowercase
 * - Replace spaces by `_`
 * @param str The original string.
 * @return The string transformed into an ID or ID part
 */
fun formatId(str: String): String {
    return  str.lowercase().replace(" ", "_")
}