package com.denzelchiu.expense_tracker.ui.format

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.denzelchiu.expense_tracker.R
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")
private val dayFormat = DateTimeFormatter.ofPattern("EEE, d MMM")
private val dayYearFormat = DateTimeFormatter.ofPattern("EEE, d MMM yyyy")
private val shortDayFormat = DateTimeFormatter.ofPattern("d MMM")
private val monthFormat = DateTimeFormatter.ofPattern("MMMM yyyy")

fun Instant.timeText(zone: ZoneId = ZoneId.systemDefault()): String = atZone(zone).format(timeFormat)

fun Instant.fullDateTimeText(zone: ZoneId = ZoneId.systemDefault()): String {
    val local = atZone(zone)
    return "${local.format(dayYearFormat)} · ${local.format(timeFormat)}"
}

fun YearMonth.label(): String = format(monthFormat)

fun java.time.LocalTime.text(): String = format(timeFormat)

/** "Today", "Yesterday", "Wed, 25 Nov", or with the year when it isn't this year. */
@Composable
fun dayLabel(date: LocalDate, today: LocalDate): String = when (date) {
    today -> stringResource(R.string.today)
    today.minusDays(1) -> stringResource(R.string.yesterday)
    else -> date.format(if (date.year == today.year) dayFormat else dayYearFormat)
}

/** "Today, 27 Nov" style text for the date field. */
@Composable
fun dateFieldLabel(date: LocalDate, today: LocalDate): String = when (date) {
    today -> stringResource(R.string.today_with_date, date.format(shortDayFormat))
    today.minusDays(1) -> stringResource(R.string.yesterday_with_date, date.format(shortDayFormat))
    else -> date.format(if (date.year == today.year) dayFormat else dayYearFormat)
}
