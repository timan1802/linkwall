package dev.linkwall.link

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SharedLinkTest {
    @Test
    fun `각 앱이 공유하는 주소 형식을 알아본다`() {
        val sharedUrls = mapOf(
            "https://vt.tiktok.com/ZSabc123/" to VideoSite.TIKTOK,
            "https://www.tiktok.com/@user/video/7106594312292453675" to VideoSite.TIKTOK,
            "https://youtu.be/jNQXAC9IVRw?si=abc" to VideoSite.YOUTUBE,
            "https://youtube.com/shorts/abc?feature=share" to VideoSite.YOUTUBE,
            "https://www.instagram.com/reel/Chunk8-jurw/?igsh=abc==" to VideoSite.INSTAGRAM,
        )
        sharedUrls.forEach { (url, site) -> assertEquals(SharedLink(url, site), SharedLink.findIn(url)) }
    }

    @Test
    fun `설명 문구에 섞인 주소를 꺼낸다`() {
        val sharedText = "이 영상 봐! https://vt.tiktok.com/ZSabc123/, 틱톡에서 보기"
        assertEquals("https://vt.tiktok.com/ZSabc123/", SharedLink.findIn(sharedText)?.url)
    }

    @Test
    fun `지원하지 않는 주소를 건너뛰고 지원하는 주소를 고른다`() {
        val sharedText = "https://example.com/a https://youtu.be/abc"
        assertEquals("https://youtu.be/abc", SharedLink.findIn(sharedText)?.url)
    }

    @Test
    fun `지원하지 않거나 사칭한 주소는 거절한다`() {
        listOf("", "링크 없음", "https://example.com/v", "https://nottiktok.com/v", "https://tiktok.com.evil.io/v")
            .forEach { assertNull(it, SharedLink.findIn(it)) }
    }
}
