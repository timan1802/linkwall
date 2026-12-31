package dev.linkwall.ui

import android.media.MediaMetadataRetriever
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.video.videoFrameMillis
import coil3.video.videoFrameOption
import dev.linkwall.R
import dev.linkwall.link.VideoSite
import dev.linkwall.video.SavedVideo

/** 검은 화면으로 시작하는 영상이 많아 첫 프레임 대신 조금 뒤 장면을 보여 준다. */
private const val THUMBNAIL_POSITION_MS = 1_000L

const val VIDEO_ASPECT_RATIO = 9f / 16f
val PagePadding = 20.dp
val ButtonHeight = 52.dp
private val TopBarHeight = 56.dp
private val ButtonIconSize = 20.dp

/** 크기와 모양은 부르는 쪽이 [modifier] 로 정한다. 장면을 읽는 동안에는 바탕색이 자리를 채운다. */
@Composable
fun Thumbnail(video: SavedVideo, modifier: Modifier = Modifier) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(video.file)
            .videoFrameMillis(THUMBNAIL_POSITION_MS)
            .videoFrameOption(MediaMetadataRetriever.OPTION_CLOSEST)
            .build(),
        contentDescription = siteName(video.site),
        contentScale = ContentScale.Crop,
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
    )
}

@Composable
fun siteName(site: VideoSite): String = stringResource(
    when (site) {
        VideoSite.TIKTOK -> R.string.site_tiktok
        VideoSite.YOUTUBE -> R.string.site_youtube
        VideoSite.INSTAGRAM -> R.string.site_instagram
    },
)

@Composable
fun PageTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.padding(top = 24.dp, bottom = 20.dp),
    )
}

@Composable
fun SecondaryText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
fun DetailTopBar(title: String, onBack: () -> Unit, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = TopBarHeight).padding(horizontal = 8.dp),
    ) {
        IconButton(onClick = onBack) { Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back)) }
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        actions()
    }
}

@Composable
fun ButtonLabel(@DrawableRes icon: Int, text: String) {
    Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(ButtonIconSize))
    Spacer(Modifier.width(8.dp))
    Text(text)
}

/** 고른 것은 바탕과 뚜렷이 구분되도록 가장 진한 색으로 채운다. */
@Composable
fun selectedChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.inverseSurface,
    selectedLabelColor = MaterialTheme.colorScheme.inverseOnSurface,
)

@Composable
fun selectedSegmentColors() = SegmentedButtonDefaults.colors(
    activeContainerColor = MaterialTheme.colorScheme.inverseSurface,
    activeContentColor = MaterialTheme.colorScheme.inverseOnSurface,
)
