package com.lunar.player

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lunar.player.ui.MainScreen
import com.lunar.player.ui.theme.LunarTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * 主 Activity。
 *
 * 职责：
 * - 开启 edge-to-edge（内容延伸到状态栏/导航栏下）
 * - 设置 Compose 内容
 *
 * 主题：v7 固定深色（纯黑底），浅色留到 M5 的设置页
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LunarTheme(darkTheme = true) {
                MainScreen()
            }
        }
    }
}
