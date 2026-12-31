package dev.linkwall.ui

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.linkwall.R
import dev.linkwall.condition.TimeWindow
import dev.linkwall.video.SavedVideo
import dev.linkwall.wallpaper.ApplyTarget
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.TextStyle

private val SectionSpacing = 24.dp
private val ChipSpacing = 8.dp

/** 요일 일곱 개가 한 줄에 들어가도록 더 좁게 둔다. */
private val DaySpacing = 4.dp

class RuleEditorActions(
    val change: ((RuleDraft) -> RuleDraft) -> Unit,
    val useCurrentPlace: () -> Unit,
    val searchPlace: (String) -> Unit,
    val permissionDenied: () -> Unit,
    val save: () -> Unit,
    val cancel: () -> Unit,
)

@Composable
fun RuleEditorScreen(
    draft: RuleDraft,
    videos: List<SavedVideo>,
    hasLocationPermission: Boolean,
    actions: RuleEditorActions,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = actions.cancel)
    Column(modifier) {
        val savesFromTopBar = isCompactHeight()
        DetailTopBar(stringResource(R.string.editor_title), onBack = actions.cancel) {
            if (savesFromTopBar) {
                missingPart(draft)?.let { SmallNote(stringResource(it)) }
                SaveButton(draft, actions.save, Modifier.padding(horizontal = 12.dp))
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PagePadding, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(SectionSpacing),
        ) {
            VideoPicker(videos, draft.videoName) { name -> actions.change { it.copy(videoName = name) } }
            TargetPicker(draft.target) { target -> actions.change { it.copy(target = target) } }
            ConditionCard { TimeCondition(draft, actions.change) }
            ConditionCard { PlaceCondition(draft, hasLocationPermission, actions) }
            SmallNote(stringResource(R.string.editor_explanation))
        }
        if (!savesFromTopBar) SaveBar(draft, actions.save)
    }
}

/** 세로 화면용. 저장 버튼은 스크롤과 상관없이 늘 보이고, 누를 수 없을 때는 무엇이 빠졌는지 알려 준다. */
@Composable
private fun SaveBar(draft: RuleDraft, onSave: () -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = PagePadding, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(ChipSpacing),
    ) {
        missingPart(draft)?.let { SmallNote(stringResource(it)) }
        SaveButton(draft, onSave, Modifier.fillMaxWidth().heightIn(min = ButtonHeight))
    }
}

@Composable
private fun SaveButton(draft: RuleDraft, onSave: () -> Unit, modifier: Modifier) {
    Button(onClick = onSave, enabled = draft.toRule() != null, modifier = modifier) {
        Text(stringResource(R.string.editor_save))
    }
}

@StringRes
private fun missingPart(draft: RuleDraft): Int? = when {
    !draft.usesTime && !draft.usesPlace -> R.string.editor_needs_condition
    draft.usesTime && draft.time.days.isEmpty() -> R.string.editor_needs_day
    draft.usesPlace && draft.place == null -> R.string.editor_no_place
    else -> null
}

@Composable
private fun VideoPicker(videos: List<SavedVideo>, selectedName: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(ChipSpacing)) {
        Text(stringResource(R.string.editor_video), style = MaterialTheme.typography.titleMedium)
        VideoRow(videos, selectedName) { onSelect(it.name) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TargetPicker(selected: ApplyTarget, onSelect: (ApplyTarget) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(ChipSpacing)) {
        Text(stringResource(R.string.editor_target), style = MaterialTheme.typography.titleMedium)
        // 한 칸만 두 줄이 되어도 세 칸의 높이를 맞춘다.
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().height(IntrinsicSize.Max)) {
            ApplyTarget.entries.forEachIndexed { index, target ->
                SegmentedButton(
                    selected = target == selected,
                    onClick = { onSelect(target) },
                    shape = SegmentedButtonDefaults.itemShape(index, ApplyTarget.entries.size),
                    icon = {},
                    colors = selectedSegmentColors(),
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    Text(
                        if (target == ApplyTarget.BOTH) stringResource(R.string.editor_target_both) else targetName(target),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun ConditionCard(content: @Composable () -> Unit) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) { content() }
    }
}

@Composable
private fun SmallNote(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun ConditionSwitch(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null, modifier = Modifier.padding(vertical = 8.dp))
    }
}

@Composable
private fun TimeCondition(draft: RuleDraft, change: ((RuleDraft) -> RuleDraft) -> Unit) {
    fun changeTime(transform: (TimeWindow) -> TimeWindow) = change { it.copy(time = transform(it.time)) }

    Column(verticalArrangement = Arrangement.spacedBy(ChipSpacing)) {
        ConditionSwitch(stringResource(R.string.editor_time), draft.usesTime) { on ->
            change { it.copy(usesTime = on) }
        }
        if (draft.usesTime) {
            Row(horizontalArrangement = Arrangement.spacedBy(DaySpacing)) {
                DayOfWeek.entries.forEach { day ->
                    val isSelected = day in draft.time.days
                    FilterChip(
                        colors = selectedChipColors(),
                        selected = isSelected,
                        onClick = { changeTime { it.copy(days = if (isSelected) it.days - day else it.days + day) } },
                        label = {
                            val fullName = dayName(day, TextStyle.FULL)
                            Text(
                                dayName(day, TextStyle.NARROW),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().semantics { contentDescription = fullName },
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(ChipSpacing)) {
                TimeButton(R.string.editor_start, draft.time.start, Modifier.weight(1f)) { start ->
                    changeTime { it.copy(start = start) }
                }
                TimeButton(R.string.editor_end, draft.time.end, Modifier.weight(1f)) { end ->
                    changeTime { it.copy(end = end) }
                }
            }
            if (draft.time.crossesMidnight) {
                SmallNote(stringResource(R.string.editor_next_day))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeButton(@StringRes labelRes: Int, time: LocalTime, modifier: Modifier, onPick: (LocalTime) -> Unit) {
    var isPicking by rememberSaveable { mutableStateOf(false) }
    Surface(
        onClick = { isPicking = true },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.background,
        modifier = modifier,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            SmallNote(stringResource(labelRes))
            Text(timeText(time), style = MaterialTheme.typography.headlineSmall)
        }
    }
    if (isPicking) {
        val picker = rememberTimePickerState(time.hour, time.minute, is24Hour = uses24Hours())
        AlertDialog(
            onDismissRequest = { isPicking = false },
            text = { TimePicker(picker) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onPick(LocalTime.of(picker.hour, picker.minute))
                        isPicking = false
                    },
                ) { Text(stringResource(R.string.editor_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { isPicking = false }) { Text(stringResource(R.string.editor_cancel)) }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlaceCondition(draft: RuleDraft, hasLocationPermission: Boolean, actions: RuleEditorActions) {
    var query by rememberSaveable { mutableStateOf("") }
    val canSearch = query.isNotBlank() && !draft.isFindingPlace
    val permissionRequest = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { granted ->
        if (granted[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            actions.change { it.copy(usesPlace = true) }
        } else {
            actions.permissionDenied()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(ChipSpacing)) {
        ConditionSwitch(stringResource(R.string.editor_place), draft.usesPlace) { on ->
            if (on && !hasLocationPermission) {
                permissionRequest.launch(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                )
            } else {
                actions.change { it.copy(usesPlace = on) }
            }
        }
        // 위치 권한을 묻기 전에 어떻게 쓰는지 알 수 있게 늘 보여 준다.
        SmallNote(stringResource(R.string.editor_location_privacy))
        if (draft.usesPlace) {
            when {
                draft.isFindingPlace -> Text(stringResource(R.string.editor_finding_place))
                draft.place != null -> Text(stringResource(R.string.editor_chosen_place, draft.place.label))
            }
            OutlinedButton(
                onClick = actions.useCurrentPlace,
                enabled = !draft.isFindingPlace,
                modifier = Modifier.fillMaxWidth(),
            ) {
                ButtonLabel(R.drawable.ic_place, stringResource(R.string.editor_use_current_place))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ChipSpacing),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.editor_address)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { if (canSearch) actions.searchPlace(query) }),
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    onClick = { actions.searchPlace(query) },
                    enabled = canSearch,
                ) { Text(stringResource(R.string.editor_search)) }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(ChipSpacing)) {
                RuleDraft.RADIUS_CHOICES_METERS.forEach { radius ->
                    FilterChip(
                        colors = selectedChipColors(),
                        selected = radius == draft.radiusMeters,
                        onClick = { actions.change { it.copy(radiusMeters = radius) } },
                        label = { Text(stringResource(R.string.editor_radius, radius)) },
                    )
                }
            }
        }
    }
}
