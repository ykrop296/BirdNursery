package com.example.birdnursery.ui.components

import androidx.compose.ui.graphics.Color

val ringColorOptions: List<Pair<String, Color>> = listOf(
    "Фиолетовый" to Color(0xFF7B3FA0),
    "Синий" to Color(0xFF2F6FDB),
    "Красный" to Color(0xFFD43A3A),
    "Черный" to Color(0xFF1E1E1E),
    "Коричневый" to Color(0xFF7A4A21),
    "Зеленый" to Color(0xFF3C9A4A)
)

fun ringColorFor(name: String): Color? = ringColorOptions.find { it.first == name }?.second