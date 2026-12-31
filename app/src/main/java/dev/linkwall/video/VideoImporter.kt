package dev.linkwall.video

import android.content.Context
import android.net.Uri
import android.util.Log
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** 고르거나 공유한 영상은 잠깐만 읽을 수 있으므로 앱 안에 복사해 둔다. */
class VideoImporter(private val context: Context, private val library: VideoLibrary) {

    /** 읽을 수 없거나 영상이 아니면 null. */
    suspend fun import(source: Uri): SavedVideo? = withContext(Dispatchers.IO) {
        val extension = videoExtension(source) ?: return@withContext null
        val partialFile = File(context.cacheDir, PARTIAL_FILE_NAME)
        try {
            val input = context.contentResolver.openInputStream(source)
                ?: throw FileNotFoundException("영상을 열 수 없음")
            input.use { partialFile.outputStream().use(it::copyTo) }
            library.add(partialFile, "${UUID.randomUUID()}.$extension")
        } catch (e: IOException) {
            Log.e(TAG, "영상 가져오기 실패", e)
            null
        } catch (e: SecurityException) {
            Log.e(TAG, "영상을 읽을 권한이 없음", e)
            null
        } finally {
            // 성공하면 이미 옮겨져 없고, 실패하면 반쯤 복사된 파일이 남는다.
            partialFile.delete()
        }
    }

    private fun videoExtension(source: Uri): String? {
        val mimeType = context.contentResolver.getType(source)?.takeIf { it.startsWith(VIDEO_MIME_PREFIX) }
        if (mimeType == null) Log.w(TAG, "영상이 아닌 파일은 가져오지 않음")
        return mimeType?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) ?: DEFAULT_EXTENSION }
    }

    private companion object {
        const val TAG = "VideoImporter"
        const val PARTIAL_FILE_NAME = "importing-video"
        const val VIDEO_MIME_PREFIX = "video/"
        const val DEFAULT_EXTENSION = "mp4"
    }
}
