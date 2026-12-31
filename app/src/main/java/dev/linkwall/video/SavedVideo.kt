package dev.linkwall.video

import dev.linkwall.link.VideoSite
import java.io.File

data class SavedVideo(val file: File, val site: VideoSite) {
    val name: String get() = file.name
}
