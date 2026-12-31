package dev.linkwall.video

import android.content.Context
import android.util.Log
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLException
import com.yausername.youtubedl_android.YoutubeDLRequest
import dev.linkwall.link.SharedLink
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed interface DownloadProgress {
    data object Preparing : DownloadProgress
    data object UpdatingExtractor : DownloadProgress
    data class Downloading(val percent: Int) : DownloadProgress
}

sealed interface DownloadResult {
    data class Success(val file: File) : DownloadResult

    /** 길이 제한이나 라이브 방송 제한에 걸려 받지 않았다. */
    data object NotAllowed : DownloadResult
    data object Failed : DownloadResult
}

class VideoDownloader(private val context: Context, private val library: VideoLibrary) {
    private val extractor = YoutubeDL.getInstance()
    private val singleDownload = Mutex()

    suspend fun download(link: SharedLink, onProgress: (DownloadProgress) -> Unit): DownloadResult =
        singleDownload.withLock {
            withContext(Dispatchers.IO) {
                try {
                    onProgress(DownloadProgress.Preparing)
                    extractor.init(context)
                    fetchWithUpdateRetry(link, onProgress)
                } catch (e: YoutubeDLException) {
                    Log.e(TAG, "영상 가져오기 실패: ${link.site}", e)
                    DownloadResult.Failed
                }
            }
        }

    /** 사이트 구조가 바뀌면 추출이 실패한다. 추출기를 최신으로 바꾸고 한 번만 다시 시도한다. */
    private fun fetchWithUpdateRetry(link: SharedLink, onProgress: (DownloadProgress) -> Unit): DownloadResult =
        try {
            fetch(link, onProgress, skipPlayerScript = true)
        } catch (e: YoutubeDLException) {
            Log.w(TAG, "추출 실패, 추출기를 업데이트한 뒤 재시도: ${link.site}", e)
            onProgress(DownloadProgress.UpdatingExtractor)
            extractor.updateYoutubeDL(context, YoutubeDL.UpdateChannel.STABLE)
            onProgress(DownloadProgress.Preparing)
            fetch(link, onProgress, skipPlayerScript = false)
        }

    /**
     * @param skipPlayerScript 유튜브 재생 스크립트를 해석하지 않는다. 휴대폰에서 몇 분씩 걸릴 수 있어 먼저 건너뛰고,
     * 그래도 안 될 때만 해석한다. 다른 사이트에는 영향이 없다.
     */
    private fun fetch(
        link: SharedLink,
        onProgress: (DownloadProgress) -> Unit,
        skipPlayerScript: Boolean,
    ): DownloadResult {
        val outputTemplate = File(library.directoryFor(link.site), OUTPUT_FILE_NAME).absolutePath
        val request = YoutubeDLRequest(link.url).apply {
            addOption("--no-playlist")
            addOption("--playlist-items", FIRST_ITEM)
            addOption("--format", VIDEO_ONLY_FIRST)
            addOption("--format-sort", PREFER_WALLPAPER_QUALITY)
            addOption("--match-filters", "!is_live & duration<=?$MAX_DURATION_SECONDS")
            addOption("--no-mtime")
            addOption("--output", outputTemplate)
            addOption("--no-simulate")
            if (skipPlayerScript) addOption("--extractor-args", SKIP_YOUTUBE_PLAYER_SCRIPT)
            // 재생 스크립트를 해석했다면 결과를 저장해 다음부터 다시 쓴다.
            addOption("--cache-dir", File(context.cacheDir, EXTRACTOR_CACHE_DIRECTORY).absolutePath)
            addOption("--progress")
            addOption("--print", "after_move:$SAVED_PATH_PREFIX%(filepath)s")
        }
        val response = extractor.execute(request) { percent, _, _ ->
            if (percent >= 0) onProgress(DownloadProgress.Downloading(percent.toInt()))
        }
        val savedFile = response.out.lineSequence()
            .firstOrNull { it.startsWith(SAVED_PATH_PREFIX) }
            ?.let { File(it.removePrefix(SAVED_PATH_PREFIX).trim()) }
            ?: return DownloadResult.NotAllowed
        // 이미 받아 둔 영상을 다시 공유해도 목록 맨 앞에 오게 한다.
        savedFile.setLastModified(System.currentTimeMillis())
        library.refresh()
        return DownloadResult.Success(savedFile)
    }

    private companion object {
        const val TAG = "VideoDownloader"
        const val MAX_DURATION_SECONDS = 600
        const val FIRST_ITEM = "1"
        const val OUTPUT_FILE_NAME = "%(id)s.%(ext)s"
        const val SKIP_YOUTUBE_PLAYER_SCRIPT = "youtube:player_skip=js"
        const val EXTRACTOR_CACHE_DIRECTORY = "extractor"
        const val SAVED_PATH_PREFIX = "SAVED:"

        /** 배경화면은 소리를 쓰지 않는다. 영상만 받으면 ffmpeg 로 합칠 필요도 없다. */
        const val VIDEO_ONLY_FIRST = "bv/bv*/b"

        /**
         * 짧은 변 1080px 까지 가장 선명한 것을 고르고, 해상도가 같으면 H.264 를 우선한다.
         * 틱톡은 1080p 를 H.265 로만 주는 경우가 있어 코덱을 먼저 따지면 540p 를 받게 된다.
         */
        const val PREFER_WALLPAPER_QUALITY = "res:1080,vcodec:h264,ext:mp4"
    }
}
