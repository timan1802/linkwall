package dev.linkwall.wallpaper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WallpaperSlotsTest {
    private val both = WallpaperSlots().assign(ApplyTarget.BOTH, "a.mp4")

    @Test
    fun `배경과 잠금에 서로 다른 영상을 지정한다`() {
        val slots = both.assign(ApplyTarget.LOCK, "b.mp4")
        assertEquals("a.mp4", slots.assigned(WallpaperSlot.HOME))
        assertEquals("b.mp4", slots.assigned(WallpaperSlot.LOCK))
    }

    @Test
    fun `한쪽만 지정하면 다른 쪽은 기본 배경으로 둔다`() {
        val slots = WallpaperSlots().assign(ApplyTarget.LOCK, "a.mp4")
        assertNull(slots.assigned(WallpaperSlot.HOME))
    }

    @Test
    fun `둘 다 쓰던 영상을 잠금에만 쓰면 배경에서는 빠진다`() {
        val slots = both.assign(ApplyTarget.LOCK, "a.mp4")
        assertNull(slots.assigned(WallpaperSlot.HOME))
        assertEquals("a.mp4", slots.assigned(WallpaperSlot.LOCK))
    }

    @Test
    fun `평소 영상으로 조건을 만들면 평소에는 기본 배경이 된다`() {
        assertEquals(WallpaperSlots(), both.reservedForRule(ApplyTarget.LOCK, "a.mp4"))
    }

    @Test
    fun `조건과 겹치지 않는 평소 영상은 그대로 둔다`() {
        assertEquals(both, both.reservedForRule(ApplyTarget.LOCK, "b.mp4"))
        val onlyHome = WallpaperSlots().assign(ApplyTarget.HOME, "a.mp4")
        assertEquals(onlyHome, onlyHome.reservedForRule(ApplyTarget.LOCK, "a.mp4"))
    }

    @Test
    fun `영상을 지우면 지정도 풀린다`() {
        assertEquals(WallpaperSlots(), both.without("a.mp4"))
    }
}
