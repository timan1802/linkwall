package dev.linkwall.condition

import dev.linkwall.wallpaper.ApplyTarget
import dev.linkwall.wallpaper.WallpaperSlot
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayRuleTest {
    private val fridayNight = TimeWindow(setOf(DayOfWeek.FRIDAY), LocalTime.of(22, 0), LocalTime.of(6, 0))
    private val fridayEvening = TimeWindow(setOf(DayOfWeek.FRIDAY), LocalTime.of(19, 0), LocalTime.of(22, 0))
    private val cityHall = Place("서울시청", GeoPoint(37.5663, 126.9779), radiusMeters = 500)
    private val gwanghwamun = GeoPoint(37.5759, 126.9769)

    /** 2027-01-01 은 금요일이다. */
    private fun friday(hour: Int, minute: Int = 0) = LocalDateTime.of(2027, 1, 1, hour, minute)

    @Test
    fun `시작 시각은 포함하고 끝 시각은 포함하지 않는다`() {
        assertFalse(friday(18, 59) in fridayEvening)
        assertTrue(friday(19) in fridayEvening)
        assertTrue(friday(21, 59) in fridayEvening)
        assertFalse(friday(22) in fridayEvening)
        assertFalse(friday(20).plusDays(1) in fridayEvening)
    }

    @Test
    fun `자정을 넘는 시간대는 다음 날 새벽까지 이어진다`() {
        assertTrue(friday(23) in fridayNight)
        assertTrue(friday(5, 59).plusDays(1) in fridayNight)
        assertFalse(friday(6).plusDays(1) in fridayNight)
        assertFalse("금요일 새벽은 목요일 밤에 속한다", friday(3) in fridayNight)
        assertFalse(friday(23).plusDays(1) in fridayNight)
    }

    @Test
    fun `일요일 밤은 월요일 새벽까지 이어진다`() {
        val sundayNight = fridayNight.copy(days = setOf(DayOfWeek.SUNDAY))
        assertTrue(friday(1).plusDays(3) in sundayNight)
    }

    @Test
    fun `시작과 끝이 같으면 하루 종일이다`() {
        val allFriday = TimeWindow(setOf(DayOfWeek.FRIDAY), LocalTime.of(9, 0), LocalTime.of(9, 0))
        assertTrue(friday(0) in allFriday)
        assertTrue(friday(23, 59) in allFriday)
        assertFalse(friday(0).plusDays(1) in allFriday)
    }

    @Test
    fun `반경 안에 있는지 거리로 판단한다`() {
        assertEquals(1_071.0, cityHall.center.distanceMetersTo(gwanghwamun), 10.0)
        assertFalse(gwanghwamun in cityHall)
        assertTrue(gwanghwamun in cityHall.copy(radiusMeters = 1_200))
    }

    @Test
    fun `시간과 장소를 둘 다 정하면 모두 맞아야 한다`() {
        val rule = PlayRule("1", "a.mp4", ApplyTarget.HOME, fridayEvening, cityHall)
        assertTrue(rule.matches(WallpaperSlot.HOME, friday(20), cityHall.center))
        assertFalse("장소가 다름", rule.matches(WallpaperSlot.HOME, friday(20), gwanghwamun))
        assertFalse("시간이 다름", rule.matches(WallpaperSlot.HOME, friday(12), cityHall.center))
        assertFalse("위치를 모름", rule.matches(WallpaperSlot.HOME, friday(20), null))
        assertFalse("다른 화면", rule.matches(WallpaperSlot.LOCK, friday(20), cityHall.center))
    }

    @Test
    fun `시간만 정하면 위치를 몰라도 된다`() {
        val rule = PlayRule("1", "a.mp4", ApplyTarget.BOTH, fridayEvening, null)
        assertTrue(rule.matches(WallpaperSlot.LOCK, friday(20), null))
    }

    @Test
    fun `아무 조건도 없는 규칙은 만들 수 없다`() {
        assertThrows(IllegalArgumentException::class.java) { PlayRule("1", "a.mp4", ApplyTarget.BOTH, null, null) }
    }

    @Test
    fun `저장했다가 읽어도 같다`() {
        val rules = listOf(
            PlayRule("1", "a.mp4", ApplyTarget.HOME, fridayNight, cityHall),
            PlayRule("2", "b.mp4", ApplyTarget.LOCK, null, cityHall),
            PlayRule("3", "c.mp4", ApplyTarget.BOTH, fridayEvening, null),
        )
        assertEquals(rules, PlayRuleJson.decode(PlayRuleJson.encode(rules)))
    }
}
