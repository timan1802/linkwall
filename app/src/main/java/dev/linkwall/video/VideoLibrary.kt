package dev.linkwall.video

import android.util.Log
import dev.linkwall.link.VideoSite
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 받은 영상을 사이트별 하위 폴더에 보관한다. */
class VideoLibrary(private val rootDirectory: File) {
    private val _videos = MutableStateFlow(scan())
    val videos: StateFlow<List<SavedVideo>> = _videos.asStateFlow()

    fun directoryFor(site: VideoSite): File =
        File(rootDirectory, site.name.lowercase()).apply { mkdirs() }

    fun refresh() {
        _videos.value = scan()
    }

    fun find(name: String): File? = scan().firstOrNull { it.name == name }?.file

    fun delete(video: SavedVideo) {
        if (!video.file.delete()) Log.w(TAG, "영상 파일을 지우지 못함: ${video.name}")
        refresh()
    }

    private fun scan(): List<SavedVideo> = VideoSite.entries
        .flatMap { site ->
            directoryFor(site).listFiles { file -> file.extension in VIDEO_EXTENSIONS }.orEmpty()
                .map { SavedVideo(it, site) }
        }
        .sortedByDescending { it.file.lastModified() }

    private companion object {
        const val TAG = "VideoLibrary"
        val VIDEO_EXTENSIONS = setOf("mp4", "webm", "mkv", "mov")
    }
}
