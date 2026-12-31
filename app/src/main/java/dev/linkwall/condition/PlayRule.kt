package dev.linkwall.condition

import dev.linkwall.wallpaper.ApplyTarget
import dev.linkwall.wallpaper.WallpaperSlot
import java.time.LocalDateTime

/** 정한 시간과 장소에서만 [videoName] 을 튼다. 둘 다 정했으면 모두 맞아야 한다. */
data class PlayRule(
    val id: String,
    val videoName: String,
    val target: ApplyTarget,
    val time: TimeWindow?,
    val place: Place?,
) {
    init {
        require(time != null || place != null) { "시간과 장소 중 하나는 있어야 한다" }
    }

    /** 위치를 모르면([location] 이 null) 장소 조건은 맞지 않은 것으로 본다. */
    fun matches(slot: WallpaperSlot, now: LocalDateTime, location: GeoPoint?): Boolean =
        slot in target.slots &&
            (time == null || now in time) &&
            (place == null || (location != null && location in place))
}
