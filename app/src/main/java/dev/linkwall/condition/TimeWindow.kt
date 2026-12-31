package dev.linkwall.condition

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * 요일과 시각 범위. 끝 시각이 시작 시각보다 이르면 다음 날까지 이어지며, 이때 요일은 시작한 날을 뜻한다.
 * 시작과 끝이 같으면 하루 종일이다.
 */
data class TimeWindow(val days: Set<DayOfWeek>, val start: LocalTime, val end: LocalTime) {

    val crossesMidnight: Boolean get() = end < start

    operator fun contains(moment: LocalDateTime): Boolean {
        val time = moment.toLocalTime()
        val startedToday = moment.dayOfWeek in days
        val startedYesterday = moment.dayOfWeek.minus(1) in days
        return when {
            start == end -> startedToday
            crossesMidnight -> (startedToday && time >= start) || (startedYesterday && time < end)
            else -> startedToday && time >= start && time < end
        }
    }
}
