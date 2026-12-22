package com.example.birdnursery.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

val ringColorOptions: List<Pair<String, Color>> = listOf(
    "Фиолетовый" to Color(0xFF7B3FA0),
    "Синий" to Color(0xFF2F6FDB),
    "Красный" to Color(0xFFD43A3A),
    "Черный" to Color(0xFF1E1E1E),
    "Коричневый" to Color(0xFF7A4A21),
    "Зеленый" to Color(0xFF3C9A4A)
)

val ringPaletteColors: List<Color> = listOf(
    Color(0xFFFF69B4), // розовый
    Color(0xFFFF8C42), // оранжевый
    Color(0xFFFFD23F), // жёлтый
    Color(0xFFF4E285), // кремовый
    Color(0xFF9BE564), // лаймовый
    Color(0xFF2EC4B6), // бирюзовый
    Color(0xFF00B4D8), // голубой
    Color(0xFF4CC9F0), // небесный
    Color(0xFF4361EE), // синий яркий
    Color(0xFF7209B7), // фиолетовый яркий
    Color(0xFFB5179E), // пурпурный
    Color(0xFFE63946), // алый
    Color(0xFF8D5524), // коричневый светлый
    Color(0xFFC0C0C0), // серебристый
    Color(0xFF808080), // серый
    Color(0xFFFFFFFF), // белый
    Color(0xFF000000), // чёрный
    Color(0xFF8AC926), // зелёный салатовый
    Color(0xFFFFB703), // золотой
    Color(0xFFA8DADC), // пастельно-голубой
    Color(0xFFCDB4DB), // лавандовый
    Color(0xFFF4A261)  // песочный
)

private fun parseRingHex(value: String): Color? {
    val hex = value.trim()
    if (!hex.startsWith("#") || hex.length != 7) return null
    val rgb = hex.substring(1).toLongOrNull(16) ?: return null
    return Color(0xFF000000L or rgb)
}

fun ringColorFor(name: String): Color? {
    ringColorOptions.find { it.first == name }?.second?.let { return it }
    return parseRingHex(name)
}

fun ringColorToHex(color: Color): String = String.format("#%06X", 0xFFFFFF and color.toArgb())

fun ringColorLabel(value: String): String {
    if (value.isBlank()) return "без цвета"
    ringColorOptions.find { it.first == value }?.let { return it.first }
    return if (parseRingHex(value) != null) "свой цвет $value" else value
}
