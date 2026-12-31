package dev.linkwall.ui

import dev.linkwall.condition.Place
import dev.linkwall.condition.PlayRule
import dev.linkwall.condition.TimeWindow
import dev.linkwall.wallpaper.ApplyTarget
import java.time.DayOfWeek
import java.time.LocalTime
import java.util.UUID

/** 아직 저장하지 않은 규칙. 스위치를 껐다 켜도 고른 값이 남도록 조건과 켜짐 여부를 따로 둔다. */
data class RuleDraft(
    val id: String,
    val videoName: String,
    val target: ApplyTarget = ApplyTarget.BOTH,
    val usesTime: Boolean = true,
    val time: TimeWindow = DEFAULT_TIME,
    val usesPlace: Boolean = false,
    val place: Place? = null,
    val radiusMeters: Int = DEFAULT_RADIUS_METERS,
    val isFindingPlace: Boolean = false,
) {
    /** 저장할 수 없는 상태면 null. */
    fun toRule(): PlayRule? {
        val isIncomplete = (!usesTime && !usesPlace) ||
            (usesTime && time.days.isEmpty()) ||
            (usesPlace && place == null)
        if (isIncomplete) return null
        return PlayRule(
            id = id,
            videoName = videoName,
            target = target,
            time = time.takeIf { usesTime },
            place = place?.copy(radiusMeters = radiusMeters)?.takeIf { usesPlace },
        )
    }

    companion object {
        val RADIUS_CHOICES_METERS = listOf(200, 500, 1_000)
        private const val DEFAULT_RADIUS_METERS = 200
        private val DEFAULT_TIME =
            TimeWindow(DayOfWeek.entries.toSet(), start = LocalTime.of(19, 0), end = LocalTime.of(23, 0))

        fun forVideo(videoName: String) = RuleDraft(id = UUID.randomUUID().toString(), videoName = videoName)

        fun from(rule: PlayRule) = RuleDraft(
            id = rule.id,
            videoName = rule.videoName,
            target = rule.target,
            usesTime = rule.time != null,
            time = rule.time ?: DEFAULT_TIME,
            usesPlace = rule.place != null,
            place = rule.place,
            radiusMeters = rule.place?.radiusMeters ?: DEFAULT_RADIUS_METERS,
        )
    }
}
