package dev.linkwall.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.linkwall.R
import dev.linkwall.video.SavedVideo
import dev.linkwall.wallpaper.ApplyTarget
import dev.linkwall.wallpaper.WallpaperSlot
import dev.linkwall.wallpaper.WallpaperSlots

class VideoDetailActions(
    val apply: (ApplyTarget) -> Unit,
    val createRule: () -> Unit,
    val stopUsing: () -> Unit,
    val delete: () -> Unit,
    val back: () -> Unit,
)

@Composable
fun VideoDetailScreen(
    video: SavedVideo,
    slots: WallpaperSlots,
    actions: VideoDetailActions,
    modifier: Modifier = Modifier,
) {
    var isConfirmingDelete by rememberSaveable { mutableStateOf(false) }
    BackHandler(onBack = actions.back)
    Column(modifier) {
        DetailTopBar(stringResource(R.string.video_label), onBack = actions.back) {
            IconButton(onClick = { isConfirmingDelete = true }) {
                Icon(painterResource(R.drawable.ic_delete), stringResource(R.string.delete_video))
            }
        }
        if (isCompactHeight()) {
            Row(
                modifier = Modifier.weight(1f).padding(horizontal = PagePadding).padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Preview(video, Modifier.fillMaxHeight())
                ApplyControls(video, slots, actions, Modifier.weight(1f).verticalScroll(rememberScrollState()))
            }
        } else {
            Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                Preview(video, Modifier.fillMaxHeight())
            }
            ApplyControls(video, slots, actions, Modifier.padding(horizontal = PagePadding, vertical = 16.dp))
        }
    }
    if (isConfirmingDelete) {
        DeleteDialog(
            onConfirm = {
                isConfirmingDelete = false
                actions.delete()
            },
            onDismiss = { isConfirmingDelete = false },
        )
    }
}

@Composable
private fun Preview(video: SavedVideo, modifier: Modifier) {
    Thumbnail(
        video,
        modifier.aspectRatio(VIDEO_ASPECT_RATIO, matchHeightConstraintsFirst = true).clip(MaterialTheme.shapes.large),
    )
}

@Composable
private fun ApplyControls(
    video: SavedVideo,
    slots: WallpaperSlots,
    actions: VideoDetailActions,
    modifier: Modifier,
) {
    val usedScreens = usedScreens(video, slots)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.apply_title), style = MaterialTheme.typography.titleLarge)
        usedScreens?.let {
            Text(
                stringResource(R.string.apply_in_use, it),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        val current = ApplyTarget.entries.firstOrNull { target ->
            target.slots == WallpaperSlot.entries.filter { slots.assigned(it) == video.name }.toSet()
        }
        TargetButton(ApplyTarget.BOTH, current, actions.apply, Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TargetButton(ApplyTarget.HOME, current, actions.apply, Modifier.weight(1f))
            TargetButton(ApplyTarget.LOCK, current, actions.apply, Modifier.weight(1f))
        }
        TextButton(
            onClick = actions.createRule,
            modifier = Modifier.fillMaxWidth().heightIn(min = ButtonHeight),
        ) { ButtonLabel(R.drawable.ic_rules, stringResource(R.string.apply_with_rule)) }
        if (usedScreens != null) {
            TextButton(
                onClick = actions.stopUsing,
                modifier = Modifier.fillMaxWidth().heightIn(min = ButtonHeight),
            ) { Text(stringResource(R.string.stop_using)) }
        }
    }
}

/** 지금 쓰는 곳에는 선택 표시를 한다. 아직 아무 데도 쓰지 않으면 '둘 다'를 권한다. */
@Composable
private fun TargetButton(
    target: ApplyTarget,
    current: ApplyTarget?,
    onApply: (ApplyTarget) -> Unit,
    modifier: Modifier,
) {
    val isCurrent = target == current
    val buttonModifier = modifier.heightIn(min = ButtonHeight).semantics { selected = isCurrent }
    val onClick = { onApply(target) }
    when {
        isCurrent -> Button(
            onClick = onClick,
            modifier = buttonModifier,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            ),
        ) { ButtonLabel(R.drawable.ic_check, targetName(target)) }

        current == null && target == ApplyTarget.BOTH ->
            Button(onClick = onClick, modifier = buttonModifier) { Text(targetName(target)) }

        else -> OutlinedButton(onClick = onClick, modifier = buttonModifier) { Text(targetName(target)) }
    }
}

@Composable
private fun DeleteDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_video_title), style = MaterialTheme.typography.titleLarge) },
        text = { Text(stringResource(R.string.delete_video_body)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.delete_confirm)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.editor_cancel)) } },
    )
}
