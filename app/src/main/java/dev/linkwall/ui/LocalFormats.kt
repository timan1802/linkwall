package dev.linkwall.ui

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAccessor
import java.util.Locale

private const val HOURS_24_SKELETON = "Hm"
private const val HOURS_12_SKELETON = "hm"
private const val DATE_SKELETON = "MMMMdEEEE"

/** 앱에 적용된 언어. 휴대폰 설정에서 앱 언어를 따로 정할 수 있어 기본 언어와 다를 수 있다. */
@Composable
private fun appLocale(): Locale = LocalConfiguration.current.locales[0]

@Composable
fun uses24Hours(): Boolean = DateFormat.is24HourFormat(LocalContext.current)

/** 휴대폰의 언어와 12·24시간 설정에 맞춘 시각. */
@Composable
fun timeText(time: TemporalAccessor): String =
    localizedText(time, if (uses24Hours()) HOURS_24_SKELETON else HOURS_12_SKELETON)

/** 월, 일, 요일. */
@Composable
fun dateText(date: TemporalAccessor): String = localizedText(date, DATE_SKELETON)

@Composable
fun dayName(day: DayOfWeek, style: TextStyle): String = day.getDisplayName(style, appLocale())

@Composable
private fun localizedText(moment: TemporalAccessor, skeleton: String): String {
    val locale = appLocale()
    return DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale).format(moment)
}
