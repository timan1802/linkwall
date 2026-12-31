package dev.linkwall.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.linkwall.R

enum class MainTab(@param:StringRes val label: Int, @param:DrawableRes val icon: Int) {
    SCREENS(R.string.tab_screens, R.drawable.ic_screens),
    VIDEOS(R.string.tab_videos, R.drawable.ic_videos),
    RULES(R.string.tab_rules, R.drawable.ic_rules),
}

/** Material 창 크기 구분에서 높이가 '좁음'인 기준. 휴대폰을 가로로 돌리면 여기에 들어간다. */
private const val COMPACT_HEIGHT_MAX_DP = 480

@Composable
fun isCompactHeight(): Boolean = LocalConfiguration.current.screenHeightDp < COMPACT_HEIGHT_MAX_DP

@Composable
fun BottomTabs(selected: MainTab, onSelect: (MainTab) -> Unit) {
    NavigationBar {
        MainTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
            )
        }
    }
}

/** 가로 화면에서는 세로 공간이 모자라 탭을 옆에 세운다. */
@Composable
fun SideTabs(selected: MainTab, onSelect: (MainTab) -> Unit) {
    NavigationRail(windowInsets = WindowInsets(0)) {
        Spacer(Modifier.weight(1f))
        MainTab.entries.forEach { tab ->
            NavigationRailItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
            )
        }
        Spacer(Modifier.weight(1f))
    }
}
