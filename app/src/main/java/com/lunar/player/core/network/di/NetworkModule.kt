package com.lunar.player.core.network.di

import android.content.Context
import android.os.Build
import android.provider.Settings
import com.lunar.player.BuildConfig
import com.lunar.player.core.crypto.TokenStore
import com.lunar.player.core.network.AuthInterceptor
import com.lunar.player.core.network.EmbyApi
import com.lunar.player.core.network.EmbyApiImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {

    @Binds
    @Singleton
    abstract fun bindEmbyApi(impl: EmbyApiImpl): EmbyApi

    companion object {

        @Provides
        @Singleton
        fun provideJson(): Json = Json {
            ignoreUnknownKeys = true      // Emby 返回字段比我们定义的多
            isLenient = true
            encodeDefaults = true
            explicitNulls = false
        }

        /**
         * DeviceId 必须稳定。
         *
         * 用 ANDROID_ID 而不是随机 UUID：
         * 否则每次重装都会在服务器上多出一个"设备"（AGENT.md §5.3）
         */
        @Provides
        @Singleton
        fun provideDeviceId(@ApplicationContext context: Context): String {
            val androidId = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ANDROID_ID,
            )
            return androidId ?: "lunar-unknown"
        }

        @Provides
        @Singleton
        fun provideAuthInterceptor(
            tokenStore: TokenStore,
            deviceId: String,
            @ApplicationContext context: Context,
        ): AuthInterceptor = AuthInterceptor(
            tokenStore = tokenStore,
            deviceId = deviceId,
            deviceName = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
            appVersion = BuildConfig.VERSION_NAME,
        )
    }
}
