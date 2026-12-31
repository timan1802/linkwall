package dev.linkwall.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import androidx.core.graphics.drawable.toBitmap

/** 휴대폰에 처음부터 들어 있는 배경 그림. */
class DefaultWallpaper(context: Context) {
    private val manager = WallpaperManager.getInstance(context)

    /** 잠금화면용 그림이 따로 없는 기기는 배경화면용을 함께 쓴다. 둘 다 없으면 null. */
    fun load(slot: WallpaperSlot, width: Int, height: Int): Bitmap? {
        val systemImage = { builtIn(WallpaperManager.FLAG_SYSTEM, width, height) }
        return when (slot) {
            WallpaperSlot.HOME -> systemImage()
            WallpaperSlot.LOCK -> builtIn(WallpaperManager.FLAG_LOCK, width, height) ?: systemImage()
        }
    }

    private fun builtIn(which: Int, width: Int, height: Int): Bitmap? =
        manager.getBuiltInDrawable(width, height, true, CENTER, CENTER, which)?.toBitmap(width, height)

    private companion object {
        const val CENTER = 0.5f
    }
}
