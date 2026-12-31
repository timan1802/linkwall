package dev.linkwall.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import dev.linkwall.R
import dev.linkwall.condition.PlayRule
import dev.linkwall.wallpaper.WallpaperSlot

@Composable
fun MainScreen(viewModel: MainViewModel, onOpenSystemConfirmation: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val videos by viewModel.videos.collectAsStateWithLifecycle()
    val slots by viewModel.slots.collectAsStateWithLifecycle()
    val rules by viewModel.rules.collectAsStateWithLifecycle()
    // 권한과 배경화면은 앱 밖에서도 바뀌므로 화면에 돌아올 때마다 다시 확인한다.
    var hasLocationPermission by remember { mutableStateOf(viewModel.hasLocationPermission()) }
    var activeSlots by remember { mutableStateOf(viewModel.activeSlots()) }
    LifecycleResumeEffect(Unit) {
        hasLocationPermission = viewModel.hasLocationPermission()
        activeSlots = viewModel.activeSlots()
        onPauseOrDispose { }
    }
    var activeRules by remember { mutableStateOf(emptyMap<WallpaperSlot, PlayRule>()) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(slots, rules, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { viewModel.watchActiveRules { activeRules = it } }
    }
    LaunchedEffect(state.needsSystemConfirmation) {
        if (state.needsSystemConfirmation) onOpenSystemConfirmation()
    }
    val snackbar = remember { SnackbarHostState() }
    Messages(state, viewModel, snackbar)

    val isDetailOpen = state.editingRule != null || state.selected != null
    val hasSideTabs = isCompactHeight()
    Scaffold(
        bottomBar = { if (!isDetailOpen && !hasSideTabs) BottomTabs(state.tab, viewModel::openTab) },
    ) { insets ->
        // 안내는 내용 위에 겹치지 않고 아래에 자리를 차지한다. 겹치면 화면 아래쪽 버튼을 가린다.
        Column(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets).imePadding()) {
            val pageModifier = Modifier.weight(1f).fillMaxWidth()
            val editingRule = state.editingRule
            val selectedVideo = state.selected
            when {
                editingRule != null -> RuleEditor(editingRule, viewModel, hasLocationPermission, pageModifier)

                selectedVideo != null -> VideoDetailScreen(
                    video = selectedVideo,
                    slots = slots,
                    actions = VideoDetailActions(
                        apply = { viewModel.apply(selectedVideo, it) },
                        createRule = { viewModel.createRule(selectedVideo) },
                        stopUsing = { viewModel.stopUsing(selectedVideo) },
                        delete = { viewModel.delete(selectedVideo) },
                        back = { viewModel.select(null) },
                    ),
                    modifier = pageModifier,
                )

                else -> Row(pageModifier) {
                    BackHandler(enabled = state.tab != MainTab.SCREENS) { viewModel.openTab(MainTab.SCREENS) }
                    if (hasSideTabs) SideTabs(state.tab, viewModel::openTab)
                    val tabModifier = Modifier.weight(1f).padding(horizontal = PagePadding)
                    when (state.tab) {
                        MainTab.SCREENS -> ScreensTab(
                            videos = videos,
                            slots = slots,
                            activeSlots = activeSlots,
                            neededSlots = viewModel.neededSlots(slots, rules),
                            activeRules = activeRules,
                            hasRules = rules.isNotEmpty(),
                            loadDefaultWallpaper = viewModel::defaultWallpaper,
                            onOpenVideo = viewModel::select,
                            onOpenRule = viewModel::editRule,
                            onChooseVideo = { viewModel.openTab(MainTab.VIDEOS) },
                            onReactivate = viewModel::reactivate,
                            modifier = tabModifier,
                        )

                        MainTab.VIDEOS -> VideosTab(
                            videos = videos,
                            slots = slots,
                            isImporting = state.isImporting,
                            onImport = viewModel::importVideo,
                            onSelect = viewModel::select,
                            modifier = tabModifier,
                        )

                        MainTab.RULES -> RulesTab(
                            rules = rules,
                            videos = videos,
                            playingRuleIds = activeRules.filterKeys(activeSlots::contains).values.map { it.id }.toSet(),
                            hasLocationPermission = hasLocationPermission,
                            onAdd = { viewModel.createRule(videos.first()) },
                            onEdit = viewModel::editRule,
                            onDelete = viewModel::deleteRule,
                            modifier = tabModifier,
                        )
                    }
                }
            }
            SnackbarHost(snackbar)
        }
    }
}

@Composable
private fun RuleEditor(
    draft: RuleDraft,
    viewModel: MainViewModel,
    hasLocationPermission: Boolean,
    modifier: Modifier,
) {
    val videos by viewModel.videos.collectAsStateWithLifecycle()
    val currentPlaceLabel = stringResource(R.string.place_saved_here)
    RuleEditorScreen(
        draft = draft,
        videos = videos,
        hasLocationPermission = hasLocationPermission,
        actions = RuleEditorActions(
            change = viewModel::changeDraft,
            useCurrentPlace = { viewModel.useCurrentPlace(currentPlaceLabel) },
            searchPlace = viewModel::searchPlace,
            permissionDenied = { viewModel.showMessage(R.string.error_location_permission) },
            save = viewModel::saveRule,
            cancel = viewModel::closeEditor,
        ),
        modifier = modifier,
    )
}

@Composable
private fun Messages(state: MainUiState, viewModel: MainViewModel, snackbar: SnackbarHostState) {
    val message = state.message?.let { stringResource(it) }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }
    val deletedMessage = stringResource(R.string.rule_deleted)
    val undoLabel = stringResource(R.string.rule_undo)
    LaunchedEffect(state.deletedRule) {
        val deleted = state.deletedRule ?: return@LaunchedEffect
        val result = snackbar.showSnackbar(deletedMessage, undoLabel, duration = SnackbarDuration.Long)
        if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete(deleted)
        viewModel.deletedRuleShown()
    }
}
