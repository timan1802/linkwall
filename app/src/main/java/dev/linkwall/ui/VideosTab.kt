package dev.linkwall.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.linkwall.R
import dev.linkwall.video.DownloadProgress
import dev.linkwall.video.SavedVideo
import dev.linkwall.wallpaper.WallpaperSlot
import dev.linkwall.wallpaper.WallpaperSlots

private const val PERCENT_MAX = 100f
private val MinCellWidth = 104.dp
private val ItemSpacing = 12.dp

@Composable
fun VideosTab(
    videos: List<SavedVideo>,
    slots: WallpaperSlots,
    progress: DownloadProgress?,
    onFetch: (String) -> Boolean,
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
                LinkInput(enabled = progress == null, onSubmit = onFetch)
                progress?.let { ProgressStatus(it) }
                if (videos.isEmpty()) EmptyGuide()
            }
        }
        items(videos, key = { it.file.path }) { video -> VideoCell(video, slots, onClick = { onSelect(video) }) }
    }
}

@Composable
private fun VideoCell(video: SavedVideo, slots: WallpaperSlots, onClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
        Text(
            siteName(video.site),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** 이 영상을 지정한 화면. 없으면 null. */
@Composable
fun usedScreens(video: SavedVideo, slots: WallpaperSlots): String? {
    val home = stringResource(R.string.in_use_home).takeIf { slots.assigned(WallpaperSlot.HOME) == video.name }
    val lock = stringResource(R.string.in_use_lock).takeIf { slots.assigned(WallpaperSlot.LOCK) == video.name }
    return listOfNotNull(home, lock).joinToString("·").ifEmpty { null }
}

/** [onSubmit] 이 false 면 쓸 수 없는 링크라는 뜻이다. 고칠 수 있도록 입력은 지우지 않는다. */
@Composable
private fun LinkInput(enabled: Boolean, onSubmit: (String) -> Boolean) {
    var text by rememberSaveable { mutableStateOf("") }
    var isRejected by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val canSubmit = enabled && text.isNotBlank()
    fun submit() {
        isRejected = !onSubmit(text)
        if (!isRejected) focus.clearFocus()
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = {
                text = it
                isRejected = false
            },
            placeholder = { Text(stringResource(R.string.link_label)) },
            singleLine = true,
            isError = isRejected,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { if (canSubmit) submit() }),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.weight(1f),
        )
        Button(enabled = canSubmit, modifier = Modifier.heightIn(min = ButtonHeight), onClick = ::submit) {
            Text(stringResource(R.string.link_download))
        }
    }
    if (isRejected) {
        Text(
            stringResource(R.string.error_unsupported_link),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
private fun ProgressStatus(progress: DownloadProgress) {
    Text(
        when (progress) {
            DownloadProgress.Preparing -> stringResource(R.string.status_preparing)
            DownloadProgress.UpdatingExtractor -> stringResource(R.string.status_updating)
            is DownloadProgress.Downloading -> stringResource(R.string.status_downloading, progress.percent)
        },
        style = MaterialTheme.typography.bodyMedium,
    )
    if (progress is DownloadProgress.Downloading) {
        LinearProgressIndicator(progress = { progress.percent / PERCENT_MAX }, modifier = Modifier.fillMaxWidth())
    } else {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    }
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
