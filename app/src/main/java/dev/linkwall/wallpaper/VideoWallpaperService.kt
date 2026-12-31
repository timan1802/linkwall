package dev.linkwall.wallpaper

import android.app.KeyguardManager
import android.app.WallpaperManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.service.wallpaper.WallpaperService
import android.util.Log
import android.view.SurfaceHolder
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import dev.linkwall.LinkWallApp
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch

class VideoWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = VideoEngine()

    @androidx.annotation.OptIn(UnstableApi::class)
    private inner class VideoEngine : Engine() {
        private val app = application as LinkWallApp
        private val keyguard = getSystemService(KeyguardManager::class.java)
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        private var player: ExoPlayer? = null
        private var hasSurface = false
        private var showing: Showing? = null

        /** 잠금을 풀 때마다 큰 그림을 다시 읽지 않도록 마지막 것을 남겨 둔다. */
        private var defaultImage: DefaultImage? = null
        private var conditionWatch: Job? = null

        /** 잠금과 배경을 오갈 때 영상이 매번 처음부터 시작하지 않도록 멈춘 위치를 기억한다. */
        private val resumePositionsMs = mutableMapOf<String, Long>()
        private var isLocked = keyguard.isKeyguardLocked

        private val unlockReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) = onUnlocked()
        }

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            // 이 신호는 시스템 UI 앱이 보내므로 NOT_EXPORTED 로 두면 받지 못한다. 시스템만 보낼 수 있는 방송이라 열어도 안전하다.
            ContextCompat.registerReceiver(
                this@VideoWallpaperService,
                unlockReceiver,
                IntentFilter(Intent.ACTION_USER_PRESENT),
                ContextCompat.RECEIVER_EXPORTED,
            )
            scope.launch {
                merge(app.slotStore.slots, app.ruleStore.rules).collect { showCurrentVideo() }
            }
        }

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            hasSurface = true
            showCurrentVideo()
        }

        /** 화면을 돌리면 크기가 달라져 그림을 다시 그려야 한다. 영상은 재생기가 알아서 맞춘다. */
        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            redrawStill()
        }

        override fun onSurfaceRedrawNeeded(holder: SurfaceHolder) {
            super.onSurfaceRedrawNeeded(holder)
            redrawStill()
        }

        private fun redrawStill() {
            (showing as? Showing.Still)?.let { drawDefaultWallpaper(it.slot) }
        }

        private fun createPlayer() = ExoPlayer.Builder(this@VideoWallpaperService).build().apply {
            trackSelectionParameters = trackSelectionParameters.buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                .build()
            videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
            repeatMode = Player.REPEAT_MODE_ONE
            addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    Log.e(TAG, "영상 재생 실패: $showing", error)
                }
            })
            setVideoSurface(surfaceHolder.surface)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            super.onVisibilityChanged(visible)
            if (visible) isLocked = keyguard.isKeyguardLocked
            conditionWatch?.cancel()
            conditionWatch = if (visible) scope.launch { app.videoChooser.watch(::showCurrentVideo) } else null
            showCurrentVideo()
        }

        override fun onCommand(
            action: String?,
            x: Int,
            y: Int,
            z: Int,
            extras: Bundle?,
            resultRequested: Boolean,
        ): Bundle? {
            if (action == COMMAND_KEYGUARD_GOING_AWAY) onUnlocked()
            return super.onCommand(action, x, y, z, extras, resultRequested)
        }

        /** 해제 신호가 온 순간에는 KeyguardManager 가 아직 잠겨 있다고 답하므로, 다시 묻지 않고 신호를 믿는다. */
        private fun onUnlocked() {
            isLocked = false
            showCurrentVideo()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            hasSurface = false
            releasePlayer()
            showing = null
            super.onSurfaceDestroyed(holder)
        }

        private fun releasePlayer() {
            rememberPosition()
            player?.release()
            player = null
        }

        private fun rememberPosition() {
            val video = showing as? Showing.Video ?: return
            player?.let { resumePositionsMs[video.name] = it.currentPosition }
        }

        override fun onDestroy() {
            unregisterReceiver(unlockReceiver)
            scope.cancel()
            super.onDestroy()
        }

        /** 지금 화면에 맞는 영상이나 기본 배경으로 바꾸고, 영상은 보일 때만 재생한다. */
        private fun showCurrentVideo() {
            if (!hasSurface) return
            val slot = currentSlot()
            val videoName = if (isPreview) previewVideo() else app.videoChooser.videoFor(slot)
            val file = videoName?.let(app.videoLibrary::find)
            if (videoName != null && file == null) Log.w(TAG, "재생할 영상이 없음: $videoName")
            val next = if (file == null) Showing.Still(slot) else Showing.Video(file.name)
            if (next != showing) {
                if (file == null) showDefaultWallpaper(slot) else play(file)
                showing = next
            }
            player?.playWhenReady = isVisible
        }

        /** 적용하기 전 확인 화면에서는 어느 화면에 지정했든 고른 영상을 보여 준다. */
        private fun previewVideo(): String? =
            WallpaperSlot.entries.firstNotNullOfOrNull(app.slotStore.slots.value::assigned)
                ?: app.ruleStore.rules.value.firstOrNull()?.videoName

        private fun play(file: File) {
            rememberPosition()
            val activePlayer = player ?: createPlayer().also { player = it }
            activePlayer.setMediaItem(MediaItem.fromUri(file.toURI().toString()), resumePositionsMs[file.name] ?: 0L)
            activePlayer.prepare()
        }

        /** 재생기가 Surface 를 잡고 있으면 그림을 그릴 수 없어 먼저 놓아준다. */
        private fun showDefaultWallpaper(slot: WallpaperSlot) {
            releasePlayer()
            drawDefaultWallpaper(slot)
        }

        private fun drawDefaultWallpaper(slot: WallpaperSlot) {
            val frame = surfaceHolder.surfaceFrame
            val image = defaultImage?.takeIf { it.slot == slot && it.width == frame.width() && it.height == frame.height() }
                ?: DefaultImage(slot, frame.width(), frame.height(), app.defaultWallpaper.load(slot, frame.width(), frame.height()))
                    .also { defaultImage = it }
            try {
                drawStillImage(surfaceHolder.surface, image.bitmap, image.width, image.height)
            } catch (e: GlUtil.GlException) {
                Log.e(TAG, "기본 배경을 그리지 못함", e)
            }
        }

        private fun currentSlot(): WallpaperSlot {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                when (wallpaperFlags) {
                    WallpaperManager.FLAG_SYSTEM -> return WallpaperSlot.HOME
                    WallpaperManager.FLAG_LOCK -> return WallpaperSlot.LOCK
                }
            }
            return if (!isPreview && isLocked) WallpaperSlot.LOCK else WallpaperSlot.HOME
        }
    }

    private sealed interface Showing {
        data class Video(val name: String) : Showing
        data class Still(val slot: WallpaperSlot) : Showing
    }

    private class DefaultImage(val slot: WallpaperSlot, val width: Int, val height: Int, val bitmap: Bitmap?)

    private companion object {
        const val TAG = "VideoWallpaper"

        /** 잠금이 풀리기 시작할 때 시스템이 보내는 명령. 공개 API 에 상수가 없어 직접 적는다. */
        const val COMMAND_KEYGUARD_GOING_AWAY = "android.wallpaper.keyguardgoingaway"
    }
}
