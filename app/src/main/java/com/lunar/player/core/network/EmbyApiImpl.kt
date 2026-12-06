package com.lunar.player.core.network

import com.lunar.player.core.crypto.TokenStore
import com.lunar.player.feature.player.data.PlaybackInfoResponse
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * EmbyApi 的 Retrofit 实现。
 *
 * 核心问题：多服务器场景下 baseUrl 是变的，但 Retrofit 实例创建后 baseUrl 固定。
 *
 * 解决方案：每个 serverId 一个 Retrofit 实例，懒加载 + 缓存。
 *
 * 这是本项目最容易做错的地方，详见 AGENT.md §5.4
 */
@Singleton
class EmbyApiImpl @Inject constructor(
    private val tokenStore: TokenStore,
    private val authInterceptor: AuthInterceptor,
    private val json: Json,
) : EmbyApi {

    /** serverId → Retrofit 实例 */
    private val retrofitCache = ConcurrentHashMap<String, Retrofit>()

    /** serverId → 实际接口 */
    private val apiCache = ConcurrentHashMap<String, EmbyService>()

    override fun baseUrlOf(serverId: String): String {
        return tokenStore.baseUrlOf(serverId)
            ?: error("服务器 $serverId 未配置地址")
    }

    override fun tokenOf(serverId: String): String {
        return tokenStore.tokenOf(serverId)
            ?: error("服务器 $serverId 未登录")
    }

    private fun service(serverId: String): EmbyService {
        return apiCache.getOrPut(serverId) {
            val baseUrl = baseUrlOf(serverId).let {
                if (it.endsWith("/")) it else "$it/"
            }
            val retrofit = retrofitCache.getOrPut(serverId) {
                Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(buildClient())
                    .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                    .build()
            }
            retrofit.create(EmbyService::class.java)
        }
    }

    private fun buildClient(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    /** 服务器地址变更时清缓存 */
    fun invalidate(serverId: String) {
        retrofitCache.remove(serverId)
        apiCache.remove(serverId)
    }

    override suspend fun getPublicSystemInfo(serverId: String): PublicSystemInfo =
        service(serverId).publicSystemInfo()

    override suspend fun authenticateByName(serverId: String, body: AuthRequest): AuthResponse =
        service(serverId).authenticate(body)

    override suspend fun getViews(serverId: String, userId: String): ItemsResponse =
        service(serverId).views(userId)

    override suspend fun getItems(
        serverId: String,
        userId: String,
        parentId: String?,
        includeItemTypes: String?,
        sortBy: String?,
        sortOrder: String?,
        startIndex: Int,
        limit: Int,
    ): ItemsResponse = service(serverId).items(
        userId = userId,
        parentId = parentId,
        includeItemTypes = includeItemTypes,
        sortBy = sortBy,
        sortOrder = sortOrder,
        startIndex = startIndex,
        limit = limit,
    )

    override suspend fun getItemDetail(serverId: String, userId: String, itemId: String): ItemDto =
        service(serverId).itemDetail(userId, itemId)

    override suspend fun getEpisodes(
        serverId: String,
        userId: String,
        seriesId: String,
        seasonId: String?,
    ): ItemsResponse = service(serverId).episodes(userId, seriesId, seasonId)

    override suspend fun getResumeItems(serverId: String, userId: String, limit: Int): ItemsResponse =
        service(serverId).resume(userId, limit)

    override suspend fun getNextUp(serverId: String, userId: String, limit: Int): ItemsResponse =
        service(serverId).nextUp(userId, limit)

    override suspend fun getLatest(
        serverId: String,
        userId: String,
        parentId: String?,
        limit: Int,
    ): List<ItemDto> = service(serverId).latest(userId, parentId, limit)

    override suspend fun getItemCounts(serverId: String, userId: String): ItemCounts =
        service(serverId).itemCounts(userId)

    override suspend fun getPlaybackInfo(
        serverId: String,
        itemId: String,
        userId: String,
    ): PlaybackInfoResponse = service(serverId).playbackInfo(itemId, userId)

    override suspend fun getMediaSegments(serverId: String, itemId: String): MediaSegmentsResponse =
        service(serverId).mediaSegments(itemId)

    override suspend fun reportPlaying(serverId: String, body: PlayingBody) {
        service(serverId).reportPlaying(body)
    }

    override suspend fun reportProgress(serverId: String, body: ProgressBody) {
        service(serverId).reportProgress(body)
    }

    override suspend fun reportStopped(serverId: String, body: StoppedBody) {
        service(serverId).reportStopped(body)
    }

    override suspend fun setFavorite(serverId: String, userId: String, itemId: String, favorite: Boolean) {
        if (favorite) service(serverId).addFavorite(userId, itemId)
        else service(serverId).removeFavorite(userId, itemId)
    }

    override suspend fun setPlayed(serverId: String, userId: String, itemId: String, played: Boolean) {
        if (played) service(serverId).markPlayed(userId, itemId)
        else service(serverId).markUnplayed(userId, itemId)
    }
}

/**
 * Retrofit 服务定义。
 * 与 EmbyApi 分开是因为 Retrofit 注解不能写在接口的 override 上。
 */
private interface EmbyService {

    @GET("System/Info/Public")
    suspend fun publicSystemInfo(): PublicSystemInfo

    @POST("Users/AuthenticateByName")
    suspend fun authenticate(@Body body: AuthRequest): AuthResponse

    @GET("Users/{userId}/Views")
    suspend fun views(@Path("userId") userId: String): ItemsResponse

    @GET("Users/{userId}/Items")
    suspend fun items(
        @Path("userId") userId: String,
        @Query("ParentId") parentId: String? = null,
        @Query("IncludeItemTypes") includeItemTypes: String? = null,
        @Query("SortBy") sortBy: String? = null,
        @Query("SortOrder") sortOrder: String? = null,
        @Query("StartIndex") startIndex: Int = 0,
        @Query("Limit") limit: Int = 60,
        @Query("Recursive") recursive: Boolean = true,
    ): ItemsResponse

    @GET("Users/{userId}/Items/{itemId}")
    suspend fun itemDetail(
        @Path("userId") userId: String,
        @Path("itemId") itemId: String,
    ): ItemDto

    @GET("Shows/{seriesId}/Episodes")
    suspend fun episodes(
        @Query("UserId") userId: String,
        @Path("seriesId") seriesId: String,
        @Query("SeasonId") seasonId: String? = null,
    ): ItemsResponse

    @GET("Users/{userId}/Items/Resume")
    suspend fun resume(
        @Path("userId") userId: String,
        @Query("Limit") limit: Int = 20,
        @Query("MediaTypes") mediaTypes: String = "Video",
    ): ItemsResponse

    @GET("Shows/NextUp")
    suspend fun nextUp(
        @Query("UserId") userId: String,
        @Query("Limit") limit: Int = 20,
    ): ItemsResponse

    @GET("Users/{userId}/Items/Latest")
    suspend fun latest(
        @Path("userId") userId: String,
        @Query("ParentId") parentId: String? = null,
        @Query("Limit") limit: Int = 20,
    ): List<ItemDto>

    @GET("Items/Counts")
    suspend fun itemCounts(@Query("UserId") userId: String): ItemCounts

    @POST("Items/{itemId}/PlaybackInfo")
    suspend fun playbackInfo(
        @Path("itemId") itemId: String,
        @Query("UserId") userId: String,
    ): PlaybackInfoResponse

    @GET("MediaSegments/{itemId}")
    suspend fun mediaSegments(@Path("itemId") itemId: String): MediaSegmentsResponse

    @POST("Sessions/Playing")
    suspend fun reportPlaying(@Body body: PlayingBody)

    @POST("Sessions/Playing/Progress")
    suspend fun reportProgress(@Body body: ProgressBody)

    @POST("Sessions/Playing/Stopped")
    suspend fun reportStopped(@Body body: StoppedBody)

    @POST("Users/{userId}/FavoriteItems/{itemId}")
    suspend fun addFavorite(
        @Path("userId") userId: String,
        @Path("itemId") itemId: String,
    )

    @DELETE("Users/{userId}/FavoriteItems/{itemId}")
    suspend fun removeFavorite(
        @Path("userId") userId: String,
        @Path("itemId") itemId: String,
    )

    @POST("Users/{userId}/PlayedItems/{itemId}")
    suspend fun markPlayed(
        @Path("userId") userId: String,
        @Path("itemId") itemId: String,
    )

    @DELETE("Users/{userId}/PlayedItems/{itemId}")
    suspend fun markUnplayed(
        @Path("userId") userId: String,
        @Path("itemId") itemId: String,
    )
}
