package com.example.birdnursery.data.model

data class BirdRing(
    val color: String = "",
    val number: String = "",
    val note: String = ""
)

fun encodeRings(rings: List<BirdRing>): String =
    rings
        .filter { it.color.isNotBlank() || it.number.isNotBlank() }
        .joinToString(";") { ring ->
            val safeColor = ring.color.replace("|", "").replace(";", "").trim()
            val safeNumber = ring.number.replace("|", "").replace(";", "").trim()
            val safeNote = ring.note.replace("|", "").replace(";", "").trim()
            "$safeColor|$safeNumber|$safeNote"
        }

fun decodeRings(encoded: String): List<BirdRing> {
    if (encoded.isBlank()) return emptyList()
    return encoded.split(";").mapNotNull { entry ->
        if (entry.isBlank()) return@mapNotNull null
        val parts = entry.split("|")
        val color = parts.getOrNull(0)?.trim().orEmpty()
        val number = parts.getOrNull(1)?.trim().orEmpty()
        val note = parts.getOrNull(2)?.trim().orEmpty()
        if (color.isBlank() && number.isBlank()) null else BirdRing(color, number, note)
    }
}

fun Bird.allRings(): List<BirdRing> {
    val result = mutableListOf<BirdRing>()
    if (ringColor.isNotBlank() || ringNumber.isNotBlank() || ringNote.isNotBlank()) {
        result.add(BirdRing(color = ringColor, number = ringNumber, note = ringNote))
    }
    result.addAll(decodeRings(extraRings))
    return result
}