package dev.linkwall.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.linkwall.R
import dev.linkwall.condition.PlayRule
import dev.linkwall.video.SavedVideo
import dev.linkwall.wallpaper.WallpaperSlot
import dev.linkwall.wallpaper.WallpaperSlots
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime

private const val PHONE_ASPECT_RATIO = 9f / 18.5f
private const val INACTIVE_ALPHA = 0.35f
private const val HOME_ICON_COUNT = 4
private const val PREVIEW_WIDTH_PX = 540
private const val PREVIEW_HEIGHT_PX = 1110
private val PhoneFrameWidth = 4.dp
private val NarrowedPhonesPadding = 28.dp
private val UsualThumbnailWidth = 56.dp
private val PhoneShape = RoundedCornerShape(24.dp)
private val PhoneScreenShape = RoundedCornerShape(20.dp)
private val OverlayShadow = Shadow(color = Color.Black.copy(alpha = 0.6f), blurRadius = 12f)

/** 밝은 영상 위에서도 시계가 읽히도록 위쪽만 어둡게 한다. */
private val ClockShade = Brush.verticalGradient(0f to Color.Black.copy(alpha = 0.6f), 0.45f to Color.Transparent)
private val HomeItemColor = Color.White.copy(alpha = 0.85f)

/**
 * 잠금화면과 배경화면에 지금 어떤 영상이 나오는지 휴대폰 모양으로 보여 준다.
 * 조건이 있으면 지금 나오는 화면과 평소 화면이 다를 수 있어, 평소 화면을 따로 보여 준다.
 */
@Composable
fun ScreensTab(
    videos: List<SavedVideo>,
    slots: WallpaperSlots,
    activeSlots: Set<WallpaperSlot>,
    neededSlots: Set<WallpaperSlot>,
    activeRules: Map<WallpaperSlot, PlayRule>,
    hasRules: Boolean,
    loadDefaultWallpaper: (WallpaperSlot, Int, Int) -> Bitmap?,
    onOpenVideo: (SavedVideo) -> Unit,
    onOpenRule: (PlayRule) -> Unit,
    onChooseVideo: () -> Unit,
    onReactivate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isReplaced = !activeSlots.containsAll(neededSlots)
    val title = stringResource(if (hasRules && !isReplaced) R.string.screens_now_title else R.string.app_name)

    @Composable
    fun Phone(slot: WallpaperSlot, phoneModifier: Modifier) {
        val activeRule = activeRules[slot]
        val playingName = activeRule?.videoName ?: slots.assigned(slot)
        val video = videos.firstOrNull { it.name == playingName }
        PhonePreview(
            slot = slot,
            video = video,
            isActive = slot in activeSlots,
            isNeeded = neededSlots.isNotEmpty(),
            isFromRule = activeRule != null,
            loadDefaultWallpaper = loadDefaultWallpaper,
            onClick = {
                when {
                    activeRule != null -> onOpenRule(activeRule)
                    video != null -> onOpenVideo(video)
                    else -> onChooseVideo()
                }
            },
            modifier = phoneModifier,
        )
    }

    @Composable
    fun Controls() {
        val note = when {
            neededSlots.isEmpty() -> stringResource(R.string.screens_guide)
            isReplaced -> stringResource(R.string.screens_inactive_note)
            else -> null
        }
        if (note != null) SecondaryText(note)
        if (isReplaced) {
            OutlinedButton(onClick = onReactivate, modifier = Modifier.fillMaxWidth().heightIn(min = ButtonHeight)) {
                Text(stringResource(R.string.screens_reactivate))
            }
        } else {
            activeRules.values.distinct().forEach { rule ->
                ActiveRuleCard(rule, activeRules.filterValues { it == rule }.keys, onClick = { onOpenRule(rule) })
            }
        }
        if (hasRules) {
            UsualScreens(videos, slots, loadDefaultWallpaper, onOpenVideo, onChooseVideo)
        } else {
            Button(onClick = onChooseVideo, modifier = Modifier.fillMaxWidth().heightIn(min = ButtonHeight)) {
                ButtonLabel(R.drawable.ic_videos, stringResource(R.string.screens_choose_video))
            }
        }
        PrivacyPolicyLink()
    }

    if (isCompactHeight()) {
        Row(
            modifier = modifier.fillMaxHeight().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            WallpaperSlot.entries.reversed().forEach { Phone(it, Modifier.fillMaxHeight()) }
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(title, style = MaterialTheme.typography.headlineMedium)
                Controls()
            }
        }
    } else {
        Column(
            modifier = modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PageTitle(title)
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                // 평소 화면이 아래에 있다는 것이 스크롤하지 않아도 보이도록 휴대폰을 조금 줄인다.
                modifier = Modifier.padding(horizontal = if (hasRules) NarrowedPhonesPadding else 0.dp),
            ) {
                WallpaperSlot.entries.reversed().forEach { Phone(it, Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(4.dp))
            Controls()
        }
    }
}

/** 지금 화면이 평소와 다른 까닭. */
@Composable
private fun ActiveRuleCard(rule: PlayRule, affectedSlots: Set<WallpaperSlot>, onClick: () -> Unit) {
    val title = affectedSlots.singleOrNull()
        ?.let { stringResource(R.string.screens_rule_on_slot, slotName(it)) }
        ?: stringResource(R.string.screens_rule_on)
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                SecondaryText(ruleSummary(rule))
            }
            Text(stringResource(R.string.screens_show_rule), style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** 조건에 맞지 않을 때 돌아갈 화면. */
@Composable
private fun UsualScreens(
    videos: List<SavedVideo>,
    slots: WallpaperSlots,
    loadDefaultWallpaper: (WallpaperSlot, Int, Int) -> Bitmap?,
    onOpenVideo: (SavedVideo) -> Unit,
    onChooseVideo: () -> Unit,
) {
    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.screens_usual_title), style = MaterialTheme.typography.titleLarge)
        SecondaryText(stringResource(R.string.screens_usual_note))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        WallpaperSlot.entries.reversed().forEach { slot ->
            val video = videos.firstOrNull { it.name == slots.assigned(slot) }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { if (video != null) onOpenVideo(video) else onChooseVideo() },
            ) {
                val thumbnailModifier = Modifier
                    .width(UsualThumbnailWidth)
                    .aspectRatio(VIDEO_ASPECT_RATIO)
                    .clip(MaterialTheme.shapes.small)
                if (video != null) {
                    Thumbnail(video, thumbnailModifier)
                } else {
                    DefaultWallpaperImage(slot, loadDefaultWallpaper, thumbnailModifier)
                }
                Column(Modifier.weight(1f)) {
                    // 독일어처럼 한 단어가 칸보다 길면 하이픈을 넣어 나눈다.
                    Text(slotName(slot), style = MaterialTheme.typography.titleMedium.copy(hyphens = Hyphens.Auto))
                    if (video == null) SecondaryText(stringResource(R.string.screens_default))
                }
            }
        }
    }
    OutlinedButton(onClick = onChooseVideo, modifier = Modifier.fillMaxWidth().heightIn(min = ButtonHeight)) {
        ButtonLabel(R.drawable.ic_videos, stringResource(R.string.screens_change_usual))
    }
}

@Composable
private fun slotName(slot: WallpaperSlot): String =
    stringResource(if (slot == WallpaperSlot.LOCK) R.string.apply_lock else R.string.apply_home)

@Composable
private fun PhonePreview(
    slot: WallpaperSlot,
    video: SavedVideo?,
    isActive: Boolean,
    isNeeded: Boolean,
    isFromRule: Boolean,
    loadDefaultWallpaper: (WallpaperSlot, Int, Int) -> Bitmap?,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val fitsHeight = isCompactHeight()
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = (if (fitsHeight) Modifier.weight(1f) else Modifier.fillMaxWidth())
                .aspectRatio(PHONE_ASPECT_RATIO, matchHeightConstraintsFirst = fitsHeight)
                .clip(PhoneShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(onClick = onClick)
                .border(PhoneFrameWidth, MaterialTheme.colorScheme.inverseSurface, PhoneShape)
                .padding(PhoneFrameWidth),
        ) {
            if (video == null && isActive) {
                DefaultWallpaperImage(slot, loadDefaultWallpaper, Modifier.fillMaxSize().clip(PhoneScreenShape))
            } else if (video == null) {
                Text(
                    stringResource(R.string.screens_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center),
                )
            } else {
                Thumbnail(
                    video,
                    Modifier.fillMaxSize().clip(PhoneScreenShape).alpha(if (isActive) 1f else INACTIVE_ALPHA),
                )
            }
            if (video != null || isActive) {
                when (slot) {
                    WallpaperSlot.LOCK -> LockOverlay()
                    WallpaperSlot.HOME -> HomeOverlay()
                }
            }
        }
        Text(
            slotName(slot),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        val status = when {
            !isActive -> R.string.screens_inactive.takeIf { isNeeded }
            video == null -> R.string.screens_default
            isFromRule -> R.string.screens_from_rule
            else -> R.string.screens_usual
        }
        // 글이 없어도 자리를 남겨 두 휴대폰의 크기가 늘 같다.
        Text(
            status?.let { stringResource(it) }.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = with(MaterialTheme.colorScheme) { if (isActive && isFromRule) primary else onSurfaceVariant },
        )
    }
}

@Composable
private fun DefaultWallpaperImage(
    slot: WallpaperSlot,
    load: (WallpaperSlot, Int, Int) -> Bitmap?,
    modifier: Modifier,
) {
    val image by produceState<Bitmap?>(initialValue = null, slot) {
        value = withContext(Dispatchers.IO) { load(slot, PREVIEW_WIDTH_PX, PREVIEW_HEIGHT_PX) }
    }
    image?.let {
        Image(
            it.asImageBitmap(),
            contentDescription = stringResource(R.string.screens_default),
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    }
}

@Composable
private fun BoxScope.LockOverlay() {
    val now = remember { LocalDateTime.now() }
    val overlayStyle = TextStyle(color = Color.White, shadow = OverlayShadow)
    Box(Modifier.fillMaxSize().clip(PhoneScreenShape).background(ClockShade))
    Column(
        modifier = Modifier.align(Alignment.TopCenter).padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(timeText(now), style = MaterialTheme.typography.headlineMedium.merge(overlayStyle))
        Text(
            dateText(now),
            style = MaterialTheme.typography.bodySmall.merge(overlayStyle),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun BoxScope.HomeOverlay() {
    Row(
        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        repeat(HOME_ICON_COUNT) { Box(Modifier.size(20.dp).background(HomeItemColor, CircleShape)) }
    }
}
