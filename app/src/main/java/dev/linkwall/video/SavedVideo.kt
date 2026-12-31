package dev.linkwall.video

import java.io.File

data class SavedVideo(val file: File) {
    val name: String get() = file.name
}
