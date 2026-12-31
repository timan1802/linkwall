package dev.linkwall.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.linkwall.R
import dev.linkwall.video.SavedVideo
import dev.linkwall.wallpaper.WallpaperSlot
import dev.linkwall.wallpaper.WallpaperSlots

private val MinCellWidth = 104.dp
private val ItemSpacing = 12.dp

@Composable
fun VideosTab(
    videos: List<SavedVideo>,
    slots: WallpaperSlots,
    isImporting: Boolean,
    onImport: (Uri) -> Unit,
    onSelect: (SavedVideo) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(MinCellWidth),
        horizontalArrangement = Arrangement.spacedBy(ItemSpacing),
        verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(ItemSpacing),
                modifier = Modifier.padding(bottom = 12.dp),
            ) {
                PageTitle(stringResource(R.string.tab_videos))
                PickVideoButton(enabled = !isImporting, onPicked = onImport)
                if (isImporting) ImportStatus()
                if (videos.isEmpty()) EmptyGuide()
            }
        }
        items(videos, key = { it.file.path }) { video -> VideoCell(video, slots, onClick = { onSelect(video) }) }
    }
}

@Composable
private fun VideoCell(video: SavedVideo, slots: WallpaperSlots, onClick: () -> Unit) {
    Box(Modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = onClick)) {
        Thumbnail(video, Modifier.fillMaxWidth().aspectRatio(VIDEO_ASPECT_RATIO))
        usedScreens(video, slots)?.let { screens ->
            Text(
                screens,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.inverseOnSurface,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .background(MaterialTheme.colorScheme.inverseSurface, MaterialTheme.shapes.small)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    }
}

/** 이 영상을 지정한 화면. 없으면 null. */
@Composable
fun usedScreens(video: SavedVideo, slots: WallpaperSlots): String? {
    val home = stringResource(R.string.in_use_home).takeIf { slots.assigned(WallpaperSlot.HOME) == video.name }
    val lock = stringResource(R.string.in_use_lock).takeIf { slots.assigned(WallpaperSlot.LOCK) == video.name }
    return listOfNotNull(home, lock).joinToString("·").ifEmpty { null }
}

/** 시스템 사진 선택기를 쓰므로 저장소 권한이 필요 없다. */
@Composable
private fun PickVideoButton(enabled: Boolean, onPicked: (Uri) -> Unit) {
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { picked -> picked?.let(onPicked) }
    Button(
        onClick = { picker.launch(PickVisualMediaRequest(PickVisualMedia.VideoOnly)) },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = ButtonHeight),
    ) { ButtonLabel(R.drawable.ic_videos, stringResource(R.string.video_pick)) }
}

@Composable
private fun ImportStatus() {
    Text(stringResource(R.string.status_importing), style = MaterialTheme.typography.bodyMedium)
    LinearProgressIndicator(Modifier.fillMaxWidth())
}

@Composable
private fun EmptyGuide() {
    Text(
        stringResource(R.string.empty_title),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 24.dp),
    )
    Text(
        stringResource(R.string.empty_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
