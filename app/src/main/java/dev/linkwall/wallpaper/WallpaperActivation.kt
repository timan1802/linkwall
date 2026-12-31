package dev.linkwall.wallpaper

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build

/** 링크월페이퍼가 지금 라이브 배경화면으로 지정되어 있는지 확인하고, 아니면 시스템 확인 화면을 연다. */
class WallpaperActivation(private val context: Context) {
    private val manager = WallpaperManager.getInstance(context)

    fun isActiveFor(target: ApplyTarget): Boolean = target.slots.all(::isActiveOn)

    private fun isActiveOn(slot: WallpaperSlot): Boolean {
        val homeIsOurs = manager.wallpaperInfo?.packageName == context.packageName
        val lockFollowsHome = manager.getWallpaperId(WallpaperManager.FLAG_LOCK) < 0
        return when {
            slot == WallpaperSlot.HOME || lockFollowsHome -> homeIsOurs
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE ->
                manager.getWallpaperInfo(WallpaperManager.FLAG_LOCK)?.packageName == context.packageName
            else -> false
        }
    }

    fun systemConfirmationIntent(): Intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(
        WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
        ComponentName(context, VideoWallpaperService::class.java),
    )
}
