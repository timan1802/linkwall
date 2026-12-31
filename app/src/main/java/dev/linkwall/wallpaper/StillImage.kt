package dev.linkwall.wallpaper

import android.graphics.Bitmap
import android.opengl.EGL14
import android.opengl.GLES20
import android.view.Surface
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.UnstableApi

private const val POSITION_ATTRIBUTE = "position"
private const val IMAGE_UNIFORM = "image"

/** 그림은 위쪽 줄부터 저장되므로 세로 좌표를 뒤집는다. */
private const val VERTEX_SHADER = """
attribute vec4 $POSITION_ATTRIBUTE;
varying vec2 imagePoint;
void main() {
  gl_Position = $POSITION_ATTRIBUTE;
  imagePoint = vec2(($POSITION_ATTRIBUTE.x + 1.0) / 2.0, (1.0 - $POSITION_ATTRIBUTE.y) / 2.0);
}
"""
private const val FRAGMENT_SHADER = """
precision mediump float;
uniform sampler2D $IMAGE_UNIFORM;
varying vec2 imagePoint;
void main() {
  gl_FragColor = texture2D($IMAGE_UNIFORM, imagePoint);
}
"""

/**
 * 화면을 채워 그림 한 장을 그린다. [image] 가 없으면 검게 채운다.
 *
 * Canvas 로 그리면 Surface 가 그 방식에 묶여 나중에 영상 재생기를 붙일 수 없다. 그래서 OpenGL 로 그리고 바로 연결을 끊는다.
 */
@OptIn(UnstableApi::class)
fun drawStillImage(surface: Surface, image: Bitmap?, width: Int, height: Int) {
    val display = GlUtil.getDefaultEglDisplay()
    val context = GlUtil.createEglContext(display)
    try {
        val eglSurface = GlUtil.createEglSurface(display, surface, C.COLOR_TRANSFER_SDR, false)
        try {
            GlUtil.focusEglSurface(display, context, eglSurface, width, height)
            GLES20.glClearColor(0f, 0f, 0f, 1f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
            if (image != null) drawImage(image)
            EGL14.eglSwapBuffers(display, eglSurface)
            GlUtil.checkGlError()
        } finally {
            GlUtil.destroyEglSurface(display, eglSurface)
        }
    } finally {
        GlUtil.destroyEglContext(display, context)
    }
}

/** 텍스처와 프로그램은 바로 뒤에 컨텍스트가 없어질 때 함께 정리된다. */
@OptIn(UnstableApi::class)
private fun drawImage(image: Bitmap) {
    val corners = GlUtil.getNormalizedCoordinateBounds()
    GlProgram(VERTEX_SHADER, FRAGMENT_SHADER).apply {
        use()
        setBufferAttribute(POSITION_ATTRIBUTE, corners, GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE)
        setSamplerTexIdUniform(IMAGE_UNIFORM, GlUtil.createTexture(image), 0)
        bindAttributesAndUniforms()
    }
    GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, corners.size / GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE)
}
