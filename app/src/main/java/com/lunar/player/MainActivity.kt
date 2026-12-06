package com.lunar.player

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.lunar.player.ui.MainScreen
import com.lunar.player.ui.theme.AccentPalette
import com.lunar.player.ui.theme.LunarTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // M0 阶段：主题状态先放在这里，M5 接 DataStore
            var accent by remember { mutableStateOf(AccentPalette.Amber) }
            var dark by remember { mutableStateOf(true) }

            LunarTheme(darkTheme = dark, accent = accent) {
                MainScreen(
                    onAccentChange = { accent = it },
                    onToggleDark = { dark = !dark },
                )
            }
        }
    }
}
