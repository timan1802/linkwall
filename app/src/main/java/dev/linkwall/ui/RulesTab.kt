package dev.linkwall.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.linkwall.R
import dev.linkwall.condition.Place
import dev.linkwall.condition.PlayRule
import dev.linkwall.condition.TimeWindow
import dev.linkwall.video.SavedVideo
import dev.linkwall.wallpaper.ApplyTarget
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

private val RuleThumbnailWidth = 56.dp

@Composable
fun RulesTab(
    rules: List<PlayRule>,
    videos: List<SavedVideo>,
    playingRuleIds: Set<String>,
    hasLocationPermission: Boolean,
    onAdd: () -> Unit,
    onEdit: (PlayRule) -> Unit,
    onDelete: (PlayRule) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            item { PageTitle(stringResource(R.string.rules_title)) }
            if (rules.isEmpty()) item { EmptyGuide() }
            items(rules, key = { it.id }) { rule ->
                RuleCard(
                    rule = rule,
                    video = videos.firstOrNull { it.name == rule.videoName },
                    isPlaying = rule.id in playingRuleIds,
                    isMissingPermission = rule.place != null && !hasLocationPermission,
                    onEdit = { onEdit(rule) },
                    onDelete = { onDelete(rule) },
                )
            }
            if (rules.size > 1) item { SecondaryText(stringResource(R.string.rules_priority)) }
        }
        Button(
            onClick = onAdd,
            enabled = videos.isNotEmpty(),
            modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth().heightIn(min = ButtonHeight),
        ) { Text(stringResource(R.string.rules_add)) }
    }
}

@Composable
private fun EmptyGuide() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.rules_empty_title), style = MaterialTheme.typography.titleMedium)
        SecondaryText(stringResource(R.string.rules_empty_body))
    }
}

@Composable
private fun RuleCard(
    rule: PlayRule,
    video: SavedVideo?,
    isPlaying: Boolean,
    isMissingPermission: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit).padding(12.dp),
        ) {
            if (video != null) {
                Thumbnail(
                    video,
                    Modifier.width(RuleThumbnailWidth).aspectRatio(VIDEO_ASPECT_RATIO).clip(MaterialTheme.shapes.small),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                rule.time?.let { ConditionLine(R.drawable.ic_rules, timeSummary(it)) }
                rule.place?.let { ConditionLine(R.drawable.ic_place, placeSummary(it)) }
                SecondaryText(targetName(rule.target))
                if (isPlaying) {
                    Text(
                        stringResource(R.string.rule_playing),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (isMissingPermission) {
                    Text(
                        stringResource(R.string.rule_needs_permission),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    painterResource(R.drawable.ic_delete),
                    stringResource(R.string.rule_delete),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ConditionLine(@DrawableRes icon: Int, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 3.dp).size(18.dp),
        )
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

/** 시간과 장소를 한 줄로 줄여 쓴 것. */
@Composable
fun ruleSummary(rule: PlayRule): String = listOfNotNull(
    rule.time?.let { timeSummary(it) },
    rule.place?.let { placeSummary(it) },
).joinToString(" · ")

@Composable
private fun placeSummary(place: Place): String =
    stringResource(R.string.rule_place_summary, place.label, place.radiusMeters)

@Composable
private fun timeSummary(time: TimeWindow): String {
    val days = if (time.days.size == DayOfWeek.entries.size) {
        stringResource(R.string.rule_every_day)
    } else {
        time.days.sorted().joinToString(" ") { shortName(it) }
    }
    val hours = when {
        time.start == time.end -> stringResource(R.string.rule_all_day)
        time.crossesMidnight -> stringResource(R.string.rule_hours_next_day, "${time.start}", "${time.end}")
        else -> stringResource(R.string.rule_hours, "${time.start}", "${time.end}")
    }
    return "$days $hours"
}

fun shortName(day: DayOfWeek): String = day.getDisplayName(TextStyle.SHORT, Locale.KOREAN)

@Composable
fun targetName(target: ApplyTarget): String = stringResource(
    when (target) {
        ApplyTarget.BOTH -> R.string.apply_both
        ApplyTarget.HOME -> R.string.apply_home
        ApplyTarget.LOCK -> R.string.apply_lock
    },
)
