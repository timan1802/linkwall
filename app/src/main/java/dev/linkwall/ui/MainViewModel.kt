package dev.linkwall.ui

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.linkwall.LinkWallApp
import dev.linkwall.R
import dev.linkwall.condition.GeoPoint
import dev.linkwall.condition.Place
import dev.linkwall.condition.PlayRule
import dev.linkwall.link.SharedLink
import dev.linkwall.video.DownloadProgress
import dev.linkwall.video.DownloadResult
import dev.linkwall.video.SavedVideo
import dev.linkwall.wallpaper.ApplyTarget
import dev.linkwall.wallpaper.WallpaperSlot
import dev.linkwall.wallpaper.WallpaperSlots
import java.time.LocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 되돌릴 수 있도록 원래 순서와 함께 기억해 둔 규칙. */
data class DeletedRule(val rule: PlayRule, val position: Int)

data class MainUiState(
    val tab: MainTab = MainTab.SCREENS,
    val progress: DownloadProgress? = null,
    val selected: SavedVideo? = null,
    val editingRule: RuleDraft? = null,
    @param:StringRes val message: Int? = null,
    val deletedRule: DeletedRule? = null,
    val needsSystemConfirmation: Boolean = false,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as LinkWallApp
    private val _state = MutableStateFlow(MainUiState())
    val state = _state.asStateFlow()
    val videos = app.videoLibrary.videos
    val slots = app.slotStore.slots
    val rules = app.ruleStore.rules

    fun fetchShared(sharedText: String) {
        if (!fetch(sharedText)) showMessage(R.string.error_unsupported_link)
    }

    /** 지원하는 영상 링크가 없으면 아무것도 하지 않고 false. */
    fun fetch(text: String): Boolean {
        val link = SharedLink.findIn(text) ?: return false
        if (_state.value.progress != null) showMessage(R.string.error_busy) else download(link)
        return true
    }

    private fun download(link: SharedLink) {
        _state.update {
            it.copy(tab = MainTab.VIDEOS, progress = DownloadProgress.Preparing, selected = null, editingRule = null)
        }
        viewModelScope.launch {
            val result = app.videoDownloader.download(link) { progress ->
                _state.update { it.copy(progress = progress) }
            }
            _state.update { it.copy(progress = null) }
            when (result) {
                is DownloadResult.Success -> select(SavedVideo(result.file, link.site))
                DownloadResult.NotAllowed -> showMessage(R.string.error_not_allowed)
                DownloadResult.Failed -> showMessage(R.string.error_failed)
            }
        }
    }

    fun openTab(tab: MainTab) = _state.update { it.copy(tab = tab) }

    fun activeSlots(): Set<WallpaperSlot> =
        ApplyTarget.entries.filter(app.wallpaperActivation::isActiveFor).flatMap { it.slots }.toSet()

    /** 지금 조건이 맞아 영상이 바뀐 화면과 그 규칙을, 달라질 때마다 알려 준다. */
    suspend fun watchActiveRules(onChange: (Map<WallpaperSlot, PlayRule>) -> Unit) = app.videoChooser.watch {
        onChange(
            WallpaperSlot.entries
                .mapNotNull { slot -> app.videoChooser.activeRule(slot)?.let { slot to it } }
                .toMap(),
        )
    }

    fun reactivate() = _state.update { it.copy(needsSystemConfirmation = true) }

    fun select(video: SavedVideo?) = _state.update { it.copy(selected = video) }

    fun apply(video: SavedVideo, target: ApplyTarget) {
        app.slotStore.assign(target, video.name)
        // 조건이 적용 중인 화면은 평소 영상을 바꿔도 그대로라 까닭을 알려 준다.
        val isHiddenByRule = target.slots.any { app.videoChooser.activeRule(it) != null }
        activate(
            target,
            nextTab = MainTab.SCREENS,
            doneMessage = if (isHiddenByRule) R.string.apply_done_later else R.string.apply_done,
        )
    }

    /** 이 영상을 쓰던 화면을 휴대폰 기본 배경으로 되돌린다. */
    fun stopUsing(video: SavedVideo) {
        app.slotStore.remove(video.name)
        _state.update { it.copy(tab = MainTab.SCREENS, selected = null, message = R.string.stop_using_done) }
    }

    /** 링크월이 켜져 있어야 하는 화면. */
    fun neededSlots(slots: WallpaperSlots, rules: List<PlayRule>): Set<WallpaperSlot> =
        WallpaperSlot.entries.filter { slots.assigned(it) != null }.toSet() + rules.flatMap { it.target.slots }

    fun defaultWallpaper(slot: WallpaperSlot, width: Int, height: Int) = app.defaultWallpaper.load(slot, width, height)

    private fun activate(target: ApplyTarget, nextTab: MainTab, @StringRes doneMessage: Int) {
        val alreadyActive = app.wallpaperActivation.isActiveFor(target)
        _state.update {
            it.copy(
                tab = nextTab,
                selected = null,
                editingRule = null,
                needsSystemConfirmation = !alreadyActive,
                message = if (alreadyActive) doneMessage else null,
            )
        }
    }

    fun systemConfirmationIntent() = app.wallpaperActivation.systemConfirmationIntent()

    fun systemConfirmationOpened() = _state.update { it.copy(needsSystemConfirmation = false) }

    fun delete(video: SavedVideo) {
        select(null)
        app.slotStore.remove(video.name)
        app.ruleStore.removeVideo(video.name)
        app.videoLibrary.delete(video)
    }

    fun hasLocationPermission(): Boolean = app.locationReader.hasPermission()

    fun createRule(video: SavedVideo) =
        _state.update { it.copy(selected = null, editingRule = RuleDraft.forVideo(video.name)) }

    fun editRule(rule: PlayRule) = _state.update { it.copy(editingRule = RuleDraft.from(rule)) }

    fun changeDraft(transform: (RuleDraft) -> RuleDraft) =
        _state.update { it.copy(editingRule = it.editingRule?.let(transform)) }

    fun closeEditor() = _state.update { it.copy(editingRule = null) }

    fun saveRule() {
        val rule = _state.value.editingRule?.toRule() ?: return
        app.ruleStore.save(rule)
        val isTimeNow = rule.time == null || LocalDateTime.now() in rule.time
        val slotsBefore = slots.value
        app.slotStore.reserveForRule(rule.target, rule.videoName)
        val doneMessage = when {
            slots.value != slotsBefore -> R.string.rule_saved_default
            isTimeNow -> R.string.rule_saved
            else -> R.string.rule_saved_later
        }
        activate(rule.target, nextTab = MainTab.RULES, doneMessage = doneMessage)
    }

    fun deleteRule(rule: PlayRule) {
        val position = rules.value.indexOf(rule)
        app.ruleStore.remove(rule.id)
        _state.update { it.copy(deletedRule = DeletedRule(rule, position)) }
    }

    fun undoDelete(deleted: DeletedRule) = app.ruleStore.restore(deleted.rule, deleted.position)

    fun deletedRuleShown() = _state.update { it.copy(deletedRule = null) }

    fun useCurrentPlace(label: String) = findPlace(R.string.error_no_location) {
        app.locationReader.current()?.let { label to it }
    }

    fun searchPlace(query: String) = findPlace(R.string.error_no_address) { app.locationReader.search(query) }

    private fun findPlace(@StringRes failureMessage: Int, find: suspend () -> Pair<String, GeoPoint>?) {
        changeDraft { it.copy(isFindingPlace = true) }
        viewModelScope.launch {
            val found = find()
            changeDraft { draft ->
                val place = found?.let { (label, center) -> Place(label, center, draft.radiusMeters) }
                draft.copy(isFindingPlace = false, place = place ?: draft.place)
            }
            if (found == null) showMessage(failureMessage)
        }
    }

    fun showMessage(@StringRes message: Int) = _state.update { it.copy(message = message) }

    fun messageShown() = _state.update { it.copy(message = null) }
}
