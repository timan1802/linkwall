package dev.linkwall

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.video.VideoFrameDecoder
import dev.linkwall.condition.LocationReader
import dev.linkwall.condition.RuleStore
import dev.linkwall.condition.VideoChooser
import dev.linkwall.video.VideoDownloader
import dev.linkwall.video.VideoLibrary
import dev.linkwall.wallpaper.DefaultWallpaper
import dev.linkwall.wallpaper.SlotStore
import dev.linkwall.wallpaper.WallpaperActivation
import java.io.File

class LinkWallApp : Application(), SingletonImageLoader.Factory {
    val videoLibrary by lazy { VideoLibrary(File(filesDir, VIDEO_DIRECTORY)) }
    val slotStore by lazy { SlotStore(this) }
    val videoDownloader by lazy { VideoDownloader(this, videoLibrary) }
    val ruleStore by lazy { RuleStore(this) }
    val locationReader by lazy { LocationReader(this) }
    val videoChooser by lazy { VideoChooser(ruleStore, slotStore, locationReader) }
    val defaultWallpaper by lazy { DefaultWallpaper(this) }
    val wallpaperActivation by lazy { WallpaperActivation(this) }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context).components { add(VideoFrameDecoder.Factory()) }.build()

    private companion object {
        const val VIDEO_DIRECTORY = "videos"
    }
}
