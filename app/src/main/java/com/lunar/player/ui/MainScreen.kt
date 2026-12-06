package com.lunar.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.lunar.player.feature.home.HomeContent
import com.lunar.player.ui.theme.AccentPalette
import com.lunar.player.ui.theme.LunarTheme

/**
 * M0 阶段的主屏骨架：只放首页 + 底部导航占位。
 * M2 会换成真正的 NavigationHost。
 */
@Composable
fun MainScreen(
    onAccentChange: (AccentPalette) -> Unit,
    onToggleDark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg),
    ) {
        Column(Modifier.fillMaxSize()) {
            HomeContent(
                modifier = Modifier.weight(1f),
                onAccentChange = onAccentChange,
                onToggleDark = onToggleDark,
            )
            BottomBarPlaceholder()
        }
    }
}

/**
 * 底部导航占位。M2 会换成带玻璃质感的悬浮胶囊。
 */
@Composable
private fun BottomBarPlaceholder(modifier: Modifier = Modifier) {
    val colors = LunarTheme.colors
    val tabs = listOf("首页" to true, "服务器" to false, "记录" to false, "设置" to false)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .height(LunarTheme.dimens.TabBarHeight)
            .background(colors.bgElevated, RoundedCornerShape(24.dp)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEach { (label, active) ->
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active) colors.accent else colors.textTertiary,
                )
            }
        }
    }
}

@Preview(name = "Home · Dark · Amber", showBackground = true, backgroundColor = 0xFF07080B)
@Composable
private fun PreviewHomeDark() {
    LunarTheme(darkTheme = true, accent = AccentPalette.Amber) {
        MainScreen(onAccentChange = {}, onToggleDark = {})
    }
}

@Preview(name = "Home · Light · Sky", showBackground = true, backgroundColor = 0xFFF4F5F8)
@Composable
private fun PreviewHomeLight() {
    LunarTheme(darkTheme = false, accent = AccentPalette.Sky) {
        MainScreen(onAccentChange = {}, onToggleDark = {})
    }
}
