package com.lunar.player.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lunar.player.feature.player.PlayerScreen

/**
 * 应用导航图。
 *
 * 路由设计（PRD.md §4.2）：
 * - home                 首页
 * - servers              服务器列表
 * - records              记录
 * - settings             设置
 * - detail/{serverId}/{itemId}   详情
 * - player/{serverId}/{itemId}   播放
 */
object Routes {
    const val HOME = "home"
    const val SERVERS = "servers"
    const val RECORDS = "records"
    const val SETTINGS = "settings"

    const val DETAIL = "detail/{serverId}/{itemId}"
    const val PLAYER = "player/{serverId}/{itemId}?title={title}&position={position}"

    fun detail(serverId: String, itemId: String) = "detail/$serverId/$itemId"

    fun player(
        serverId: String,
        itemId: String,
        title: String = "",
        positionMs: Long = 0L,
    ): String {
        val encodedTitle = java.net.URLEncoder.encode(title, "UTF-8")
        return "player/$serverId/$itemId?title=$encodedTitle&position=$positionMs"
    }
}

@Composable
fun LunarNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.HOME,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        // TODO(M2): 接真正的首页
        composable(Routes.HOME) {
            // 占位，M2 替换
        }

        composable(Routes.SERVERS) { }
        composable(Routes.RECORDS) { }
        composable(Routes.SETTINGS) { }

        // TODO(M3): 接真正的详情页
        composable(
            route = Routes.DETAIL,
            arguments = listOf(
                navArgument("serverId") { type = NavType.StringType },
                navArgument("itemId") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val serverId = backStackEntry.arguments?.getString("serverId").orEmpty()
            val itemId = backStackEntry.arguments?.getString("itemId").orEmpty()
            // 占位
        }

        // 播放器
        composable(
            route = Routes.PLAYER,
            arguments = listOf(
                navArgument("serverId") { type = NavType.StringType },
                navArgument("itemId") { type = NavType.StringType },
                navArgument("title") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("position") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) { backStackEntry ->
            val serverId = backStackEntry.arguments?.getString("serverId").orEmpty()
            val itemId = backStackEntry.arguments?.getString("itemId").orEmpty()
            val title = java.net.URLDecoder.decode(
                backStackEntry.arguments?.getString("title").orEmpty(), "UTF-8"
            )
            val position = backStackEntry.arguments?.getLong("position") ?: 0L

            PlayerScreen(
                serverId = serverId,
                itemId = itemId,
                userId = "",   // TODO: 从当前服务器上下文取
                title = title,
                startPositionMs = position,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
