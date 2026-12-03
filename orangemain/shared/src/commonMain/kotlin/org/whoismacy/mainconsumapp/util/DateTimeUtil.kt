package org.whoismacy.mainconsumapp.util

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

object DateTimeUtil {

    private val shortMonths =
        listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    fun now(): LocalDateTime {
        return Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    }

    fun nowString(): String {
        return now().toString()
    }

    fun formatDisplay(dateTimeString: String): String {
        val dateTime = parseLocalDateTime(dateTimeString) ?: return dateTimeString
        val day = dateTime.day.toString().padStart(2, '0')
        val month = dateTime.month.number.toString().padStart(2, '0')
        val (displayHour, minute, amPm) = formatTimeParts(dateTime)
        return "$day/$month/${dateTime.year}  $displayHour:$minute $amPm"
    }

    fun formatDate(dateTimeString: String): String {
        val dateTime = parseLocalDateTime(dateTimeString) ?: return dateTimeString
        val day = dateTime.day.toString().padStart(2, '0')
        val month = dateTime.month.number.toString().padStart(2, '0')
        return "$day/$month/${dateTime.year}"
    }

    fun formatSimpleDateTime(dateTimeString: String): String {
        if (dateTimeString.isBlank()) return "—"
        val dateTime = parseLocalDateTime(dateTimeString) ?: return dateTimeString
        val monthName = shortMonths.getOrElse(dateTime.month.number - 1) { dateTime.month.number.toString() }
        val (displayHour, minute, amPm) = formatTimeParts(dateTime)
        return "$monthName ${dateTime.day}, ${dateTime.year} · $displayHour:$minute $amPm"
    }

    private fun formatTimeParts(dateTime: LocalDateTime): Triple<Int, String, String> {
        val hour = dateTime.hour
        val minute = dateTime.minute.toString().padStart(2, '0')
        val amPm = if (hour < 12) "AM" else "PM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return Triple(displayHour, minute, amPm)
    }

    private fun parseLocalDateTime(dateTimeString: String): LocalDateTime? {
        val trimmed = dateTimeString.trim()
        if (trimmed.isEmpty()) return null
        return runCatching { LocalDateTime.parse(trimmed) }.getOrNull()
            ?: runCatching { Instant.parse(trimmed).toLocalDateTime(TimeZone.currentSystemDefault()) }.getOrNull()
    }
}
