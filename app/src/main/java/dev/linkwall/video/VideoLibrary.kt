package dev.linkwall.video

import android.util.Log
import java.io.File
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 가져온 영상을 앱 전용 폴더에 보관한다. */
class VideoLibrary(private val directory: File) {
    private val _videos = MutableStateFlow(scan())
    val videos: StateFlow<List<SavedVideo>> = _videos.asStateFlow()

    /** 다 복사한 [completeFile] 을 [name] 으로 옮겨 넣는다. 복사가 덜 된 파일은 목록에 나타나지 않는다. */
    @Throws(IOException::class)
    fun add(completeFile: File, name: String): SavedVideo {
        directory.mkdirs()
        val savedFile = File(directory, name)
        if (!completeFile.renameTo(savedFile)) throw IOException("영상을 보관함으로 옮기지 못함: $name")
        refresh()
        return SavedVideo(savedFile)
    }

    fun find(name: String): File? = scan().firstOrNull { it.name == name }?.file

    fun delete(video: SavedVideo) {
        if (!video.file.delete()) Log.w(TAG, "영상 파일을 지우지 못함: ${video.name}")
        refresh()
    }

    private fun refresh() {
        _videos.value = scan()
    }

    private fun scan(): List<SavedVideo> = directory.listFiles().orEmpty()
        .map(::SavedVideo)
        .sortedByDescending { it.file.lastModified() }

    private companion object {
        const val TAG = "VideoLibrary"
    }
}
