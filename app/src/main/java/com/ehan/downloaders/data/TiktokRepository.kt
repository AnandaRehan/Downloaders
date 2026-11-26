package com.ehan.downloaders.data

import com.ehan.downloaders.AppConfig
import com.ehan.downloaders.model.Author
import com.ehan.downloaders.model.DownloadOption
import com.ehan.downloaders.model.DownloadType
import com.ehan.downloaders.model.MediaResult
import com.ehan.downloaders.model.Stats
import com.ehan.downloaders.util.Format
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class TiktokResponse(
    val msg: String? = null,
    val code: Int? = null,
    val error: String? = null,
    val data: TiktokData? = null,
)

@Serializable
private data class TiktokData(
    val id: String? = null,
    @SerialName("aweme_id") val awemeId: String? = null,
    val title: String? = null,
    val author: TiktokAuthor? = null,
    @SerialName("origin_cover") val originCover: String? = null,
    @SerialName("ai_dynamic_cover") val aiDynamicCover: String? = null,
    val cover: String? = null,
    val duration: Long? = null,
    @SerialName("play_count") val playCount: Long? = null,
    @SerialName("digg_count") val diggCount: Long? = null,
    @SerialName("comment_count") val commentCount: Long? = null,
    @SerialName("share_count") val shareCount: Long? = null,
    val hdplay: String? = null,
    val play: String? = null,
    val wmplay: String? = null,
    val music: String? = null,
    @SerialName("music_info") val musicInfo: TiktokMusicInfo? = null,
)

@Serializable
private data class TiktokAuthor(
    val nickname: String? = null,
    @SerialName("unique_id") val uniqueId: String? = null,
    val avatar: String? = null,
)

@Serializable
private data class TiktokMusicInfo(val play: String? = null)

object TiktokRepository {

    private val serializer = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) { json(serializer) }
        install(HttpTimeout) {
            requestTimeoutMillis = AppConfig.REQUEST_TIMEOUT_MS
            connectTimeoutMillis = AppConfig.REQUEST_TIMEOUT_MS
            socketTimeoutMillis = AppConfig.REQUEST_TIMEOUT_MS
        }
    }

    suspend fun resolve(url: String): MediaResult = withContext(Dispatchers.IO) {
        val apiKey = AppConfig.TIKTOK_API_KEY.trim()
        if (apiKey.isEmpty()) {
            throw IllegalStateException(
                "API key TikTok belum diisi. Buka AppConfig.kt, isi TIKTOK_API_KEY, lalu jalankan ulang aplikasi.",
            )
        }

        try {
            val response = client.get(AppConfig.TIKTOK_ENDPOINT) {
                parameter("url", url)
                parameter("hd", "1")
                header("x-tikwmapi-key", apiKey)
            }

            val status = response.status.value
            when (status) {
                401, 403 -> throw IllegalStateException(
                    "API key ditolak. Periksa kembali AppConfig.TIKTOK_API_KEY.",
                )
                !in 200..299 -> throw IllegalStateException("Server menolak permintaan (HTTP $status).")
            }

            val payload: TiktokResponse = response.body()
            val data = payload.data
            if ((payload.msg != "success" && payload.code != 0) || data == null) {
                throw IllegalStateException(
                    payload.msg ?: payload.error ?: "Gagal mengambil data dari TikTok.",
                )
            }

            val rawAuthor = data.author
            val username = Format.sanitizeFilename(rawAuthor?.uniqueId ?: "tiktok")
            val id = Format.sanitizeFilename(data.id ?: data.awemeId ?: "video")

            MediaResult(
                platform = "tiktok",
                title = data.title?.takeIf { it.isNotBlank() } ?: "Tanpa judul",
                author = Author(
                    name = rawAuthor?.nickname?.takeIf { it.isNotBlank() } ?: "Tidak diketahui",
                    username = rawAuthor?.uniqueId?.let { "@$it" } ?: "",
                    avatar = Format.safeUrl(rawAuthor?.avatar).orEmpty(),
                ),
                thumbnail = listOf(data.originCover, data.aiDynamicCover, data.cover)
                    .firstNotNullOfOrNull { Format.safeUrl(it) }
                    .orEmpty(),
                duration = data.duration ?: 0,
                stats = Stats(
                    views = data.playCount ?: 0,
                    likes = data.diggCount ?: 0,
                    comments = data.commentCount ?: 0,
                    shares = data.shareCount ?: 0,
                ),
                sourceUrl = url,
                downloads = buildDownloads(data, username, id),
            )
        } catch (e: IllegalStateException) {
            throw e
        } catch (e: Exception) {
            if (e is TimeoutCancellationException ||
                e::class.simpleName?.contains("timeout", ignoreCase = true) == true
            ) {
                throw IllegalStateException("Permintaan terlalu lama dan dihentikan. Coba lagi.")
            }
            throw IllegalStateException(e.message ?: "Gagal terhubung ke server. Periksa koneksi internet.")
        }
    }

    private fun buildDownloads(data: TiktokData, username: String, id: String): List<DownloadOption> {
        val items = mutableListOf<DownloadOption>()

        fun add(
            label: String,
            sublabel: String,
            rawUrl: String?,
            suffix: String,
            type: DownloadType,
            accent: Boolean = false,
        ) {
            val safe = Format.safeUrl(rawUrl) ?: return
            items += DownloadOption(
                label = label,
                sublabel = sublabel,
                url = safe,
                filename = "tiktok-$username-$id$suffix",
                type = type,
                accent = accent,
            )
        }

        add("HD", "Tanpa watermark", data.hdplay, "-hd.mp4", DownloadType.VIDEO, accent = true)
        add("SD", "Tanpa watermark", data.play, "-sd.mp4", DownloadType.VIDEO)
        add("Video", "Dengan watermark", data.wmplay, "-wm.mp4", DownloadType.VIDEO)
        add("Audio", "MP3", data.music ?: data.musicInfo?.play, ".mp3", DownloadType.AUDIO)

        return items
    }
}
