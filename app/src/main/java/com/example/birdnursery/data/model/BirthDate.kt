package com.example.birdnursery.data.model

import java.util.Calendar

private val MONTH_NAMES = listOf(
    "Январь",
    "Февраль",
    "Март",
    "Апрель",
    "Май",
    "Июнь",
    "Июль",
    "Август",
    "Сентябрь",
    "Октябрь",
    "Ноябрь",
    "Декабрь"
)

/**
 * Поддерживает "MM.yyyy" (2 части) и старый "dd.MM.yyyy" (3 части).
 * Возвращает месяц (1..12 или null) и год строкой.
 */
fun parseBirthMonthYear(value: String): Pair<Int?, String> {
    val trimmed = value.trim()
    if (trimmed.isEmpty()) return null to ""
    val parts = trimmed.split(".").map { it.trim() }
    return when (parts.size) {
        2 -> {
            val month = parts[0].toIntOrNull()
            val year = parts[1]
            (month?.takeIf { it in 1..12 }) to year
        }
        3 -> {
            val month = parts[1].toIntOrNull()
            val year = parts[2]
            (month?.takeIf { it in 1..12 }) to year
        }
        else -> null to trimmed
    }
}

/**
 * "MM.yyyy" если месяц 1..12 и год не пустой, иначе "".
 */
fun formatBirthDateStorage(month: Int?, year: String): String {
    val y = year.trim()
    if (month == null || month !in 1..12 || y.isEmpty()) return ""
    return String.format("%02d.%s", month, y)
}

/**
 * "Май 2025", при нераспознанном формате — исходная строка.
 */
fun formatBirthDateLabel(value: String): String {
    val trimmed = value.trim()
    if (trimmed.isEmpty()) return value
    val parts = trimmed.split(".").map { it.trim() }
    if (parts.size != 2 && parts.size != 3) return value
    val monthIndex = if (parts.size == 2) 0 else 1
    val month = parts[monthIndex].toIntOrNull() ?: return value
    if (month !in 1..12) return value
    val year = if (parts.size == 2) parts[1] else parts[2]
    if (year.isEmpty()) return value
    return "${MONTH_NAMES[month - 1]} $year"
}

/**
 * Возраст по месяцу/году.
 */
fun calculateAgeFromBirthDate(value: String): String {
    val (month, year) = parseBirthMonthYear(value)
    if (month == null) return ""
    val yearInt = year.trim().toIntOrNull() ?: return ""
    val now = Calendar.getInstance()
    val nowYear = now.get(Calendar.YEAR)
    val nowMonth = now.get(Calendar.MONTH) + 1
    var totalMonths = (nowYear - yearInt) * 12 + (nowMonth - month)
    if (totalMonths < 0) return ""
    if (totalMonths < 1) return "меньше месяца"
    if (totalMonths < 12) return "$totalMonths мес"
    val y = totalMonths / 12
    val m = totalMonths % 12
    return if (m == 0) "$y г" else "$y г $m мес"
}