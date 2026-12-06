package com.lunar.player.core.network

import com.lunar.player.core.crypto.TokenStore
import okhttp3.Interceptor
import okhttp3.Response

/**
 * 认证拦截器。
 *
 * Emby 的鉴权头格式（PRD.md §7.1）：
 * - 基础头：X-Emby-Authorization: MediaBrowser Client="...", Device="...", DeviceId="...", Version="..."
 * - 有 token 时：X-Emby-Token: <accessToken>
 *
 * 关键：Client / Device / DeviceId / Version 四个字段必须都有，
 * 缺一个部分服务器会拒绝（AGENT.md §5.3）
 */
class AuthInterceptor(
    private val tokenStore: TokenStore,
    private val deviceId: String,
    private val deviceName: String,
    private val appVersion: String,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        // 从 URL 的 host 推断是哪个服务器
        val serverId = tokenStore.serverIdForHost(request.url.host)
        val token = serverId?.let { tokenStore.tokenOf(it) }

        val builder = request.newBuilder()

        // 基础鉴权头（永远带）
        builder.header(
            "X-Emby-Authorization",
            buildString {
                append("MediaBrowser")
                append(" Client=\"LunarPlayer\"")
                append(" Device=\"$deviceName\"")
                append(" DeviceId=\"$deviceId\"")
                append(" Version=\"$appVersion\"")
            }
        )

        // 有 token 就带上
        token?.let { builder.header("X-Emby-Token", it) }

        return chain.proceed(builder.build())
    }
}
