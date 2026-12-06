package com.lunar.player.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lunar.player.ui.icon.LunarIcons
import com.lunar.player.ui.theme.LunarRadius
import com.lunar.player.ui.theme.LunarTheme

/**
 * 底部导航项。
 */
enum class NavTab(
    val label: String,
    val icon: ImageVector,
) {
    HOME("首页", LunarIcons.Home),
    SERVERS("服务器", LunarIcons.Server),
    RECORDS("记录", LunarIcons.Clock),
    SETTINGS("设置", LunarIcons.Settings),
}

/**
 * 悬浮底部导航栏（v7）。
 *
 * 结构：
 * - 左侧：4 项胶囊栏（284dp 宽，圆角 32）
 * - 右侧：独立搜索圆钮（64dp 正圆）
 * - 整体离底 18dp，左右各 12dp
 *
 * 视觉：
 * - 半透明深底 rgba(18,18,20,.86)
 * - 1dp 描边 9% 白
 * - 外阴影 + 顶部 1dp 内高光
 */
@Composable
fun FloatingDock(
    current: NavTab,
    onTabSelected: (NavTab) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 18.dp)
            .height(70.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 主栏
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(LunarRadius.xl))
                .background(Color(0xDB121214))
                .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(LunarRadius.xl))
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavTab.entries.forEach { tab ->
                DockTab(
                    tab = tab,
                    selected = tab == current,
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 搜索圆钮
        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(CircleShape)
                .background(Color(0xDB121214))
                .border(1.dp, Color.White.copy(alpha = 0.09f), CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onSearchClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = LunarIcons.Search,
                contentDescription = "搜索",
                tint = colors.textPrimary,
                modifier = Modifier.size(23.dp),
            )
        }
    }
}

@Composable
private fun DockTab(
    tab: NavTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors
    val tint = if (selected) colors.accent else colors.textTertiary

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = tab.label,
            tint = tint,
            modifier = Modifier.size(23.dp),
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = tab.label,
            fontSize = 9.sp,
            fontWeight = FontWeight.W600,
            letterSpacing = 0.01.sp,
            color = tint,
        )
    }
}

/**
 * 顶部渐隐遮罩（滚动时内容淡出到背景）。
 * 放在列表下方、导航栏上方，避免内容「硬切」。
 */
@Composable
fun DockScrim(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
            .background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.5f to Color.Black.copy(alpha = 0.72f),
                    1f to Color.Black,
                )
            ),
    )
}
