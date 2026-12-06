package com.lunar.player.ui.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * 自绘图标集（细线描边 1.5px）。
 *
 * 为什么不用 Material Icons：
 * - Material 图标是填充风格，与 v7 的细线语言不符
 * - material-icons-extended 会增加 2MB 包体
 *
 * 尺寸约定：viewBox 24×24，线宽 1.5
 */
object LunarIcons {

    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply(block).build()

    /** 细线五角星（未选中） */
    val StarOutline: ImageVector by lazy {
        icon("StarOutline") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 3.6f)
                lineTo(14.5f, 9f)
                lineTo(20.4f, 9.7f)
                lineTo(16f, 13.7f)
                lineTo(17.2f, 19.5f)
                lineTo(12f, 16.6f)
                lineTo(6.8f, 19.5f)
                lineTo(8f, 13.7f)
                lineTo(3.6f, 9.7f)
                lineTo(9.5f, 9f)
                close()
            }
        }
    }

    /** 实心五角星（已收藏） */
    val StarFilled: ImageVector by lazy {
        icon("StarFilled") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 3.6f)
                lineTo(14.5f, 9f)
                lineTo(20.4f, 9.7f)
                lineTo(16f, 13.7f)
                lineTo(17.2f, 19.5f)
                lineTo(12f, 16.6f)
                lineTo(6.8f, 19.5f)
                lineTo(8f, 13.7f)
                lineTo(3.6f, 9.7f)
                lineTo(9.5f, 9f)
                close()
            }
        }
    }

    /** 首页 */
    val Home: ImageVector by lazy {
        icon("Home") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 10.5f)
                lineTo(12f, 4f)
                lineTo(20f, 10.5f)
                verticalLineTo(20f)
                arcTo(1f, 1f, 0f, false, true, 19f, 21f)
                horizontalLineTo(15f)
                verticalLineTo(15f)
                horizontalLineTo(9f)
                verticalLineTo(21f)
                horizontalLineTo(5f)
                arcTo(1f, 1f, 0f, false, true, 4f, 20f)
                close()
            }
        }
    }

    /** 服务器 */
    val Server: ImageVector by lazy {
        icon("Server") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // 上层
                moveTo(3f, 4f)
                horizontalLineTo(21f)
                verticalLineTo(10.5f)
                horizontalLineTo(3f)
                close()
                // 下层
                moveTo(3f, 13.5f)
                horizontalLineTo(21f)
                verticalLineTo(20f)
                horizontalLineTo(3f)
                close()
            }
        }
    }

    /** 记录（时钟） */
    val Clock: ImageVector by lazy {
        icon("Clock") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // 圆
                moveTo(20.5f, 12f)
                arcTo(8.5f, 8.5f, 0f, true, true, 3.5f, 12f)
                arcTo(8.5f, 8.5f, 0f, true, true, 20.5f, 12f)
                close()
                // 指针
                moveTo(12f, 7.5f)
                verticalLineTo(12f)
                lineTo(15f, 14f)
            }
        }
    }

    /** 设置（滑块，比齿轮更现代） */
    val Settings: ImageVector by lazy {
        icon("Settings") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // 上排
                moveTo(4f, 7f)
                horizontalLineTo(13f)
                moveTo(17f, 7f)
                horizontalLineTo(20f)
                // 下排
                moveTo(4f, 17f)
                horizontalLineTo(7f)
                moveTo(11f, 17f)
                horizontalLineTo(20f)
            }
            // 两个圆点
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
            ) {
                moveTo(17.2f, 7f)
                arcTo(2.2f, 2.2f, 0f, true, true, 12.8f, 7f)
                arcTo(2.2f, 2.2f, 0f, true, true, 17.2f, 7f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
            ) {
                moveTo(11.2f, 17f)
                arcTo(2.2f, 2.2f, 0f, true, true, 6.8f, 17f)
                arcTo(2.2f, 2.2f, 0f, true, true, 11.2f, 17f)
                close()
            }
        }
    }

    /** 搜索 */
    val Search: ImageVector by lazy {
        icon("Search") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(17f, 10.5f)
                arcTo(6.5f, 6.5f, 0f, true, true, 4f, 10.5f)
                arcTo(6.5f, 6.5f, 0f, true, true, 17f, 10.5f)
                close()
                moveTo(15.5f, 15.5f)
                lineTo(21f, 21f)
            }
        }
    }

    /** 播放 */
    val Play: ImageVector by lazy {
        icon("Play") {
            path(fill = SolidColor(Color.White)) {
                moveTo(8f, 5.2f)
                verticalLineTo(18.8f)
                lineTo(19f, 12f)
                close()
            }
        }
    }

    /** 暂停 */
    val Pause: ImageVector by lazy {
        icon("Pause") {
            path(fill = SolidColor(Color.White)) {
                moveTo(8f, 5f)
                horizontalLineTo(11f)
                verticalLineTo(19f)
                horizontalLineTo(8f)
                close()
                moveTo(13f, 5f)
                horizontalLineTo(16f)
                verticalLineTo(19f)
                horizontalLineTo(13f)
                close()
            }
        }
    }

    /** 返回 */
    val Back: ImageVector by lazy {
        icon("Back") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(15f, 6f)
                lineTo(9f, 12f)
                lineTo(15f, 18f)
            }
        }
    }

    /** 更多（三点） */
    val More: ImageVector by lazy {
        icon("More") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 4.2f)
                arcTo(1.3f, 1.3f, 0f, true, true, 12f, 6.8f)
                arcTo(1.3f, 1.3f, 0f, true, true, 12f, 4.2f)
                close()
                moveTo(12f, 10.7f)
                arcTo(1.3f, 1.3f, 0f, true, true, 12f, 13.3f)
                arcTo(1.3f, 1.3f, 0f, true, true, 12f, 10.7f)
                close()
                moveTo(12f, 17.2f)
                arcTo(1.3f, 1.3f, 0f, true, true, 12f, 19.8f)
                arcTo(1.3f, 1.3f, 0f, true, true, 12f, 17.2f)
                close()
            }
        }
    }

    /** 勾（已看完） */
    val Check: ImageVector by lazy {
        icon("Check") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 12.5f)
                lineTo(9.5f, 18f)
                lineTo(20f, 6.5f)
            }
        }
    }

    /** 右箭头（查看全部） */
    val ChevronRight: ImageVector by lazy {
        icon("ChevronRight") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9f, 6f)
                lineTo(15f, 12f)
                lineTo(9f, 18f)
            }
        }
    }

    /** 下箭头（展开） */
    val ChevronDown: ImageVector by lazy {
        icon("ChevronDown") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6f, 9f)
                lineTo(12f, 15f)
                lineTo(18f, 9f)
            }
        }
    }

    /** 全屏 */
    val Fullscreen: ImageVector by lazy {
        icon("Fullscreen") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 9f)
                verticalLineTo(4f)
                horizontalLineTo(9f)
                moveTo(20f, 9f)
                verticalLineTo(4f)
                horizontalLineTo(15f)
                moveTo(4f, 15f)
                verticalLineTo(20f)
                horizontalLineTo(9f)
                moveTo(20f, 15f)
                verticalLineTo(20f)
                horizontalLineTo(15f)
            }
        }
    }

    /** 字幕 */
    val Subtitle: ImageVector by lazy {
        icon("Subtitle") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 5f)
                horizontalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 21f, 7f)
                verticalLineTo(17f)
                arcTo(2f, 2f, 0f, false, true, 19f, 19f)
                horizontalLineTo(5f)
                arcTo(2f, 2f, 0f, false, true, 3f, 17f)
                verticalLineTo(7f)
                arcTo(2f, 2f, 0f, false, true, 5f, 5f)
                close()
                moveTo(7f, 14f)
                horizontalLineTo(11f)
                moveTo(13f, 14f)
                horizontalLineTo(17f)
            }
        }
    }

    /** 音轨 */
    val Audio: ImageVector by lazy {
        icon("Audio") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 9f)
                verticalLineTo(15f)
                horizontalLineTo(8f)
                lineTo(13f, 19f)
                verticalLineTo(5f)
                lineTo(8f, 9f)
                close()
                moveTo(17f, 9f)
                arcTo(4f, 4f, 0f, false, true, 17f, 15f)
            }
        }
    }

    /** 弹幕 */
    val Danmaku: ImageVector by lazy {
        icon("Danmaku") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(4f, 6.5f)
                horizontalLineTo(20f)
                moveTo(4f, 11.5f)
                horizontalLineTo(13f)
                moveTo(4f, 16.5f)
                horizontalLineTo(16f)
                moveTo(4f, 21f)
                horizontalLineTo(10f)
            }
        }
    }
}
