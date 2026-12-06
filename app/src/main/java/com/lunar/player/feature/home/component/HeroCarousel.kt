package com.lunar.player.feature.home.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lunar.player.feature.home.model.HeroItem
import com.lunar.player.ui.icon.LunarIcons
import com.lunar.player.ui.theme.LunarRadius
import com.lunar.player.ui.theme.LunarTheme
import kotlinx.coroutines.delay

/**
 * 首页轮播（v7 设计）。
 *
 * 特性：
 * - 16:9 满宽，214dp 高，无圆角
 * - 标题 + 英文名压在图片底部
 * - 简介 + 元信息在图下方
 * - 左右拖动切换，一次一张
 * - 指示条在右下，可点击
 * - 自动播放 6s
 */
@Composable
fun HeroCarousel(
    items: List<HeroItem>,
    onHeroClick: (HeroItem) -> Unit,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = true,
) {
    if (items.isEmpty()) return
    val colors = LunarTheme.colors

    var index by remember { mutableIntStateOf(0) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableFloatStateOf(0f) }

    val animatedOffset by animateFloatAsState(
        targetValue = dragOffset,
        animationSpec = tween(durationMillis = if (isDragging > 0f) 0 else 320),
        label = "heroOffset",
    )

    // 自动播放
    if (autoPlay && items.size > 1) {
        LaunchedEffect(index, isDragging) {
            if (isDragging == 0f) {
                delay(6000)
                index = (index + 1) % items.size
            }
        }
    }

    val current = items[index]

    Column(modifier) {
        // ---------- 图片区 ----------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(214.dp)
                .pointerInput(items.size) {
                    detectHorizontalDragGestures(
                        onDragStart = { isDragging = 1f },
                        onDragEnd = {
                            val threshold = size.width * 0.22f
                            if (dragOffset < -threshold) {
                                index = (index + 1) % items.size
                            } else if (dragOffset > threshold) {
                                index = (index - 1 + items.size) % items.size
                            }
                            dragOffset = 0f
                            isDragging = 0f
                        },
                        onDragCancel = {
                            dragOffset = 0f
                            isDragging = 0f
                        },
                    ) { change, amount ->
                        dragOffset += amount
                        change.consume()
                    }
                },
        ) {
            // 背景图（或占位色）
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(current.placeholderColor)
                    .then(
                        if (animatedOffset != 0f) {
                            Modifier.offset(x = (animatedOffset / 6).dp)
                        } else Modifier
                    ),
            )

            // 上下渐变遮罩
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.52f),
                            0.22f to Color.Transparent,
                            0.38f to Color.Transparent,
                            0.70f to Color.Black.copy(alpha = 0.58f),
                            1f to Color.Black.copy(alpha = 0.88f),
                        )
                    ),
            )

            // 顶部：胶囊 + 星星
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CapsuleChip(text = "全部媒体库")
                CircleIconButton(onClick = { }) {
                    StarIcon(color = Color.White)
                }
            }

            // 底部：标题压图
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 16.dp),
            ) {
                Text(
                    text = current.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.W800,
                    letterSpacing = (-0.025).em(),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = current.subtitle,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.W500,
                    letterSpacing = 0.06.em(),
                    color = Color.White.copy(alpha = 0.54f),
                    maxLines = 1,
                )
            }
        }

        // ---------- 图下：简介 + 元信息 ----------
        Column(modifier = Modifier.padding(horizontal = 20.dp).padding(top = 15.dp)) {
            Text(
                text = current.overview,
                fontSize = 12.5.sp,
                lineHeight = 20.sp,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(13.dp))
            MetaRow(
                items = listOf(current.year, current.duration, current.genres, "★ ${current.score}"),
            )
            Spacer(Modifier.height(14.dp))
            // 指示条（右下）
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { i, _ ->
                    Box(
                        modifier = Modifier
                            .padding(start = if (i == 0) 0.dp else 4.dp)
                            .width(if (i == index) 20.dp else 10.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (i == index) colors.accent
                                else Color.White.copy(alpha = 0.14f)
                            )
                            .pointerInput(i) {
                                detectTapGestures { index = i }
                            },
                    )
                }
            }
        }
    }
}

/** 元信息行：值 + 发丝竖线分隔 */
@Composable
private fun MetaRow(items: List<String>) {
    val colors = LunarTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        items.forEachIndexed { i, s ->
            if (i > 0) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 9.dp)
                        .width(1.dp)
                        .height(10.dp)
                        .background(colors.lineStrong),
                )
            }
            Text(
                text = s,
                fontSize = 10.sp,
                color = colors.textTertiary,
            )
        }
    }
}

// ---------- 基础组件（首页复用） ----------

@Composable
fun CapsuleChip(
    text: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color.Black.copy(alpha = 0.42f))
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.W600,
            color = Color.White,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = "⌄",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.75f),
        )
    }
}

@Composable
fun CircleIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color.Black.copy(alpha = 0.42f))
            .pointerInput(Unit) { detectTapGestures { onClick() } },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** 细线五角星（v7 图标风格） */
@Composable
fun StarIcon(
    color: Color,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
) {
    Icon(
        imageVector = if (filled) LunarIcons.StarFilled else LunarIcons.StarOutline,
        contentDescription = "收藏",
        tint = color,
        modifier = modifier.size(15.dp),
    )
}

private fun Double.em(): androidx.compose.ui.unit.TextUnit =
    androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Em)
