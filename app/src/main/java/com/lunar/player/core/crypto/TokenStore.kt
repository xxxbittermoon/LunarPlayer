package com.lunar.player.core.crypto

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 凭据存储。
 *
 * 约束（AGENT.md §6.1）：只能用 EncryptedSharedPreferences，
 * 禁止明文 SharedPreferences / Room / 日志
 */
@Singleton
class TokenStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs: SharedPreferences = run {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context,
            "lunar_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    /** serverId → baseUrl 的映射，用于动态 baseUrl */
    private val _serverHosts = MutableStateFlow<Map<String, String>>(loadServerHosts())
    val serverHosts: StateFlow<Map<String, String>> = _serverHosts.asStateFlow()

    // ---------- Token ----------

    fun tokenOf(serverId: String): String? = prefs.getString("token_$serverId", null)

    fun saveToken(serverId: String, token: String) {
        prefs.edit().putString("token_$serverId", token).apply()
    }

    fun removeToken(serverId: String) {
        prefs.edit().remove("token_$serverId").apply()
    }

    // ---------- 用户 ----------

    fun userIdOf(serverId: String): String? = prefs.getString("user_$serverId", null)

    fun saveUserId(serverId: String, userId: String) {
        prefs.edit().putString("user_$serverId", userId).apply()
    }

    // ---------- 服务器地址 ----------

    fun baseUrlOf(serverId: String): String? = prefs.getString("base_$serverId", null)

    fun saveBaseUrl(serverId: String, baseUrl: String) {
        prefs.edit().putString("base_$serverId", baseUrl).apply()
        _serverHosts.value = loadServerHosts()
    }

    /** 从 host 反查 serverId（AuthInterceptor 用） */
    fun serverIdForHost(host: String): String? {
        return _serverHosts.value.entries.firstOrNull { (_, h) -> h == host }?.key
    }

    /** 所有已保存的服务器 */
    fun allServerIds(): List<String> {
        return prefs.all.keys
            .filter { it.startsWith("base_") }
            .map { it.removePrefix("base_") }
    }

    private fun loadServerHosts(): Map<String, String> {
        val result = mutableMapOf<String, String>()
        prefs.all.forEach { (key, value) ->
            if (key.startsWith("base_") && value is String) {
                val serverId = key.removePrefix("base_")
                val host = runCatching {
                    java.net.URI(value).host
                }.getOrNull()
                if (host != null) result[serverId] = host
            }
        }
        return result
    }
}
