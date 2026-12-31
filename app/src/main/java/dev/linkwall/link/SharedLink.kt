package dev.linkwall.link

import java.net.URI
import java.net.URISyntaxException

enum class VideoSite(private val domains: Set<String>) {
    TIKTOK(setOf("tiktok.com")),
    YOUTUBE(setOf("youtube.com", "youtu.be")),
    INSTAGRAM(setOf("instagram.com"));

    private fun owns(host: String): Boolean = domains.any { host == it || host.endsWith(".$it") }

    companion object {
        fun ofHost(host: String): VideoSite? = entries.firstOrNull { it.owns(host.lowercase()) }
    }
}

data class SharedLink(val url: String, val site: VideoSite) {
    companion object {
        private val WEB_URL = Regex("""https?://[^\s<>"]+""", RegexOption.IGNORE_CASE)
        private val TRAILING_PUNCTUATION = charArrayOf('.', ',', ')', ']', '!', '?', '\'')

        /** 공유 텍스트에는 제목이나 안내 문구가 섞여 오므로, 그 안에서 지원하는 사이트의 첫 주소를 고른다. */
        fun findIn(sharedText: String): SharedLink? = WEB_URL.findAll(sharedText)
            .map { it.value.trimEnd(*TRAILING_PUNCTUATION) }
            .firstNotNullOfOrNull { url -> hostOf(url)?.let(VideoSite::ofHost)?.let { SharedLink(url, it) } }

        private fun hostOf(url: String): String? = try {
            URI(url).host
        } catch (_: URISyntaxException) {
            // 사용자가 넣은 글이라 잘못된 주소가 흔하다. 지원하지 않는 링크로 취급한다.
            null
        }
    }
}
