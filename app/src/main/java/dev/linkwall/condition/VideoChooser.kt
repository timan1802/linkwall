package dev.linkwall.condition

import android.os.SystemClock
import android.util.Log
import dev.linkwall.wallpaper.SlotStore
import dev.linkwall.wallpaper.WallpaperSlot
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import java.time.LocalDateTime

/** 지금 시각과 위치에 맞는 규칙이 있으면 그 영상을, 없으면 화면에 지정한 평소 영상을 고른다. */
class VideoChooser(
    private val ruleStore: RuleStore,
    private val slotStore: SlotStore,
    private val locationReader: LocationReader,
) {
    private var lastLocation: GeoPoint? = null
    private var locatedAtMs = Long.MIN_VALUE

    /** 지금 [slot] 에 적용되는 규칙. 없으면 null. */
    fun activeRule(slot: WallpaperSlot): PlayRule? {
        val now = LocalDateTime.now()
        val location = lastLocation.takeIf { locationAgeMs() < LOCATION_EXPIRES_AFTER.inWholeMilliseconds }
        return ruleStore.rules.value.firstOrNull { it.matches(slot, now, location) }
    }

    /** null 이면 휴대폰 기본 배경을 보여 준다. */
    fun videoFor(slot: WallpaperSlot): String? = activeRule(slot)?.videoName ?: slotStore.slots.value.assigned(slot)

    /** 멈출 때까지 분이 바뀔 때마다 [onCheck] 를 부른다. 화면이 보이는 동안에만 돌려야 한다. */
    suspend fun watch(onCheck: () -> Unit) {
        while (true) {
            onCheck()
            refreshLocation()
            onCheck()
            val secondsLeftInMinute = SECONDS_PER_MINUTE - LocalDateTime.now().second
            delay(secondsLeftInMinute.seconds)
        }
    }

    /** 장소 규칙이 있고 마지막 확인이 오래됐을 때만 위치를 다시 읽는다. */
    suspend fun refreshLocation() {
        val needsLocation = ruleStore.rules.value.any { it.place != null }
        if (!needsLocation || locationAgeMs() < LOCATION_REFRESH_INTERVAL.inWholeMilliseconds) return
        val location = locationReader.current()
        if (location == null) {
            Log.w(TAG, "현재 위치를 알 수 없음 (권한 있음: ${locationReader.hasPermission()})")
            return
        }
        lastLocation = location
        locatedAtMs = SystemClock.elapsedRealtime()
    }

    private fun locationAgeMs(): Long =
        if (locatedAtMs == Long.MIN_VALUE) Long.MAX_VALUE else SystemClock.elapsedRealtime() - locatedAtMs

    private companion object {
        const val TAG = "VideoChooser"
        const val SECONDS_PER_MINUTE = 60
        val LOCATION_REFRESH_INTERVAL = 3.minutes
        val LOCATION_EXPIRES_AFTER = 30.minutes
    }
}
