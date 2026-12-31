package dev.linkwall.wallpaper

enum class WallpaperSlot { HOME, LOCK }

enum class ApplyTarget(val slots: Set<WallpaperSlot>) {
    BOTH(setOf(WallpaperSlot.HOME, WallpaperSlot.LOCK)),
    HOME(setOf(WallpaperSlot.HOME)),
    LOCK(setOf(WallpaperSlot.LOCK)),
}

/** 화면별로 평소에 틀 영상 파일 이름. 지정하지 않은 화면에는 휴대폰 기본 배경이 나온다. */
data class WallpaperSlots(private val videoNames: Map<WallpaperSlot, String> = emptyMap()) {

    fun assigned(slot: WallpaperSlot): String? = videoNames[slot]

    /** [target] 에만 쓰겠다는 뜻이므로, 다른 화면에 있던 같은 영상은 뺀다. */
    fun assign(target: ApplyTarget, videoName: String): WallpaperSlots =
        WallpaperSlots(without(videoName).videoNames + target.slots.associateWith { videoName })

    /** 평소에도 나오던 영상으로 조건을 만들면 바뀌는 것이 보이지 않으므로, 조건에 맞을 때만 나오도록 평소 지정에서 뺀다. */
    fun reservedForRule(target: ApplyTarget, videoName: String): WallpaperSlots =
        if (target.slots.any { videoNames[it] == videoName }) without(videoName) else this

    fun without(videoName: String): WallpaperSlots =
        WallpaperSlots(videoNames.filterValues { it != videoName })
}
