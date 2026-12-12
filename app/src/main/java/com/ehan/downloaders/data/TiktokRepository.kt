package com.ehan.downloaders.data

import com.ehan.downloaders.AppConfig
import com.ehan.downloaders.model.Author
import com.ehan.downloaders.model.DownloadOption
import com.ehan.downloaders.model.DownloadType
import com.ehan.downloaders.model.MediaResult
import com.ehan.downloaders.model.Stats
import com.ehan.downloaders.util.FileName
import com.ehan.downloaders.util.Format
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.header
import io.ktor.client.statement.request
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.HttpRedirect
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class TiktokResponse(
    val msg: String? = null,
    val code: Int? = null,
    val error: String? = null,
    val data: TiktokData? = null,
    /** Beberapa endpoint memakai `message` alih-alih `msg`. */
    val message: String? = null,
)

@Serializable
data class TiktokData(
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
    /** URL foto untuk postingan slide / photo mode. */
    val images: List<String?>? = null,
    /** URL video untuk foto live. Posisi sejajar dengan [images]. */
    @SerialName("live_images") val liveImages: List<String?>? = null,
    @kotlinx.serialization.Transient val sourceUrl: String? = null,
)

@Serializable
data class TiktokAuthor(
    val nickname: String? = null,
    @SerialName("unique_id") val uniqueId: String? = null,
    val avatar: String? = null,
)

@Serializable
data class TiktokMusicInfo(val play: String? = null)

/** Respons `/dashboard_api/user/info` untuk menguji kunci dan membaca kuota. */
@Serializable
data class TikwmAccountResponse(
    val code: Int? = null,
    val msg: String? = null,
    val data: TikwmAccountData? = null,
)

@Serializable
data class TikwmAccountData(
    val username: String? = null,
    @SerialName("plan_name") val planName: String? = null,
    val quota: Long? = null,
    @SerialName("used_quota") val usedQuota: Long? = null,
    @SerialName("quota_remaining") val quotaRemaining: Long? = null,
)

/** Ringkasan akun TikWM yang ditampilkan setelah tombol "Uji" ditekan. */
data class TikwmAccountInfo(
    val username: String? = null,
    val planName: String? = null,
    val quota: Long? = null,
    val usedQuota: Long? = null,
    val quotaRemaining: Long? = null,
)

private val localData: Map<String, TiktokResponse> = mapOf(
    "tiktoktest1" to TiktokResponse( // https://vt.tiktok.com/ZSsrVctF8/
        code = 0,
        msg = "success",
        data = TiktokData(
            id = "7711631296107203847",
            awemeId = "v14025g50000dc2jeq7og65np6l87s8g",
            title = "Mau deploy website tanpa biaya? Kenali lima layanan hosting gratis beserta kelebihan dan batasannya, mulai dari website statis hingga aplikasi berbasis PHP. #HostingGratis #WebDevelopment #Cloudflare #Vercel #Developer",
            author = TiktokAuthor(
                nickname = "K1NZETTT",
                uniqueId = "alieee27_",
                avatar = "https://p19-common-sign.tiktokcdn-us.com/tos-alisg-avt-0068/65c222b5c10e8c1fa0a2e11d90723f90~tplv-tiktokx-cropcenter-q:300:300:q70.jpeg?dr=8834&refresh_token=beca7196&x-expires=1795791600&x-signature=WdLe01cLeujOaeXspFlEmPgOsOY%3D&t=223449c4&ps=87d6e48a&shp=d05b14bd&shcp=1d1a97fc&idc=useast5&sc=avatar&s=AWEME_DETAIL"
            ),
            originCover = "https://p19-common-sign.tiktokcdn-us.com/tos-alisg-p-0037/o0bTrBQvdBDHgUAoQQQCBe1KiUF7VB4EHBOkfT~tplv-tiktokx-shrink-aq:360:360:q75.webp?dr=11731&refresh_token=012d1409&x-expires=1795791600&x-signature=NCA7x3xHI%2BxXvbCRB%2B97HYDWmpE%3D&t=bacd0480&ps=d97f9a4f&shp=d05b14bd&shcp=1d1a97fc&idc=useast5&biz_tag=tt_video&s=AWEME_DETAIL&sc=feed_cover",
            aiDynamicCover = "https://p19-common-sign.tiktokcdn-us.com/tos-alisg-p-0037/oUAM8KjfrWEsAoD3EeDF5fFmA8wCAAsEaoNAIE~tplv-tiktokx-origin.image?dr=8606&refresh_token=8370fcc3&x-expires=1795791600&x-signature=yBImXlVqdsfEXIW7KDm42hBorik%3D&t=bacd0480&ps=4f5296ae&shp=d05b14bd&shcp=1d1a97fc&idc=useast5&biz_tag=tt_video&s=AWEME_DETAIL&sc=dynamic_cover",
            cover = "https://p19-common-sign.tiktokcdn-us.com/tos-alisg-p-0037/oUAM8KjfrWEsAoD3EeDF5fFmA8wCAAsEaoNAIE~tplv-tiktokx-cropcenter-q:300:400:q70.jpeg?dr=8596&refresh_token=b0f6726d&x-expires=1795791600&x-signature=h%2Fo4srGesRVmgbSTgUX43U1cnTI%3D&t=bacd0480&ps=933b5bde&shp=d05b14bd&shcp=1d1a97fc&idc=useast5&sc=cover&biz_tag=tt_video&s=AWEME_DETAIL",
            duration = 171,
            playCount = 22472,
            diggCount = 22772,
            commentCount = 19,
            shareCount = 296,
            hdplay = "https://v16.tokcdn.com/03fe5d73cbabff2ad59288c0724a7883/6b04d380/7711631296107203847_original.mp4",
            play = "https://v16m.tiktokcdn-us.com/b421dd54054be88283a6a8ec47a82520/6b089e83/video/tos/alisg/tos-alisg-pve-0037/oo6IfADBib4BfFVUrk4odgUCgQEKB1jIKUvTEH/?a=1233&bti=OUBzOTg7QGo6OjZAL3AjLTAzYCMxNDNg&&bt=245&ft=nF.Th0sq17TvjSDXYSxRK~Lsb6~OJ5lRpsnzXtG&mime_type=video_mp4&rc=OWQzNTc2NGZpaDQzZDhkOUBpanY7OXE5cnRtZjMzODgzNEAyNjA0L2NgNTQxXzQ1NDFhYSM1NGltMmQ0Yi9hLS1kLzFzcw%3D%3D&vvpl=1&l=20261126150008AF2C6D8D8753EC07C1B3&btag=e00090000",
            wmplay = "https://api16-normal-useast5.tiktokv.us/aweme/v1/play/?video_id=v14025g50000dc2jeq7og65np6l87s8g&line=0&watermark=0&logo_name=tiktok_m&source=AWEME_DETAIL&file_id=d64a758a70b14e7f8cc1f32472309a56&item_id=7711631296107203847&signaturev3=dmlkZW9faWQ7ZmlsZV9pZDtpdGVtX2lkLjZkOTFjMGYwM2MzOGI4YmU2MGM2NzZlZTQ3YmU4MDky&shp=d05b14bd&shcp=-",
            music = "https://v16-ies-music.tiktokcdn-us.com/30b9eb56ae2547b682a760e244f51cd8/6b118550/video/tos/alisg/tos-alisg-v-27dcd7/okCGQesYQDaDeFlkAeAoNfE3FQJmAgF8MCPBFQ/?a=583965&bti=OUBzOTg7QGo6OjZAL3AjLTAzYCMxNDNg&&bt=125&ft=nk.4i0sq17TvjSDXYSxRK~Lsb6~OJ5lRpsnzXtG&mime_type=audio_mpeg&rc=OjQ4OTY0O2Y2ZDhmOmY4PEBpamdkO3g5cnFtZjMzODU8NEAxNl8wYzZhXzQxNmIyLzNiYSMtY2ItMmRrYy9hLS1kMS1zcw%3D%3D&vvpl=1&l=20261126150008AF2C6D8D8753EC07C1B3&btag=e00090000&shp=d05b14bd&shcp=-",
            musicInfo = TiktokMusicInfo(
                play = "https://v16-ies-music.tiktokcdn-us.com/30b9eb56ae2547b682a760e244f51cd8/6b118550/video/tos/alisg/tos-alisg-v-27dcd7/okCGQesYQDaDeFlkAeAoNfE3FQJmAgF8MCPBFQ/?a=583965&bti=OUBzOTg7QGo6OjZAL3AjLTAzYCMxNDNg&&bt=125&ft=nk.4i0sq17TvjSDXYSxRK~Lsb6~OJ5lRpsnzXtG&mime_type=audio_mpeg&rc=OjQ4OTY0O2Y2ZDhmOmY4PEBpamdkO3g5cnFtZjMzODU8NEAxNl8wYzZhXzQxNmIyLzNiYSMtY2ItMmRrYy9hLS1kMS1zcw%3D%3D&vvpl=1&l=20261126150008AF2C6D8D8753EC07C1B3&btag=e00090000&shp=d05b14bd&shcp=-"
            )
        )
    ),
)

object TiktokRepository {

    private val serializer = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        // Sebagian respons mengirim `code` sebagai string, mis. {"code":"10401"}.
        isLenient = true
    }

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) { json(serializer) }
        install(HttpTimeout) {
            requestTimeoutMillis = AppConfig.REQUEST_TIMEOUT_MS
            connectTimeoutMillis = AppConfig.REQUEST_TIMEOUT_MS
            socketTimeoutMillis = AppConfig.REQUEST_TIMEOUT_MS
        }
        followRedirects = true
        install(HttpRedirect) {
            allowHttpsDowngrade = true
        }
    }

    suspend fun getTest(): MediaResult? {
        val key = localData.keys.randomOrNull()
        if (key == null) {
            return null
        }
        return resolve(key)
    }

    suspend fun resolveFinalUrl(url: String): String {
            val lower = url.lowercase()
            if (!lower.contains("tt.site") && !lower.contains("vt.tiktok.com") && !lower.contains("vm.tiktok.com")) {
                return url
            }
            return try {
                val response = client.get(url) {
                    header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                }
                response.request.url.toString().ifBlank { url }
            } catch (_: Exception) {
                url
            }
    }

    suspend fun fetch(url: String, isHd: Boolean = true): TiktokResponse = withContext(Dispatchers.IO) {
        val hd = if (isHd) "1" else "0"
        val cleanUrl = extractTikTokUrl(url) ?: url
        val apiKey = AppRuntimeSettings.tikwmApiKey.trim()
        if (apiKey.isEmpty()) {
            throw IllegalStateException(
                "Kunci API TikTok belum diisi. Buka Pengaturan → API TikTok untuk menambahkan kunci.",
            )
        }

        val targetUrl = resolveFinalUrl(cleanUrl)
        var sourceUrl = targetUrl
        withNetworkErrors {
            var response = requestTikwm(targetUrl, hd, apiKey)
            if (targetUrl != cleanUrl && !response.status.isSuccess()) {
                val fallbackResponse = requestTikwm(cleanUrl, hd, apiKey)
                if (fallbackResponse.status.isSuccess()) {
                    sourceUrl = cleanUrl
                    response = fallbackResponse
                }
            }

            when (val status = response.status.value) {
                401, 403 -> throw IllegalStateException(
                    "Kunci API ditolak. Periksa kembali kunci di Pengaturan → API TikTok.",
                )
                429 -> throw IllegalStateException(
                    "Batas permintaan API tercapai. Tunggu sebentar lalu coba lagi.",
                )
                !in 200..299 -> throw IllegalStateException("Server menolak permintaan (HTTP $status).")
            }
            val res: TiktokResponse = response.body()
            when (res.code) {
                1009 -> throw IllegalStateException(
                    "Kunci API belum dikirim. Periksa pengaturan API TikTok.",
                )
                1010, 10401 -> throw IllegalStateException(
                    "Kunci API tidak dikenali. Periksa kunci di Pengaturan → API TikTok.",
                )
                10429 -> throw IllegalStateException(
                    "Batas permintaan per menit tercapai. Tunggu sebentar lalu coba lagi.",
                )
                10430 -> throw IllegalStateException(
                    "Kuota API sudah habis. Periksa paket di dashboard TikWM.",
                )
            }
            res.copy(data = res.data?.copy(sourceUrl = sourceUrl))
        }
    }

    suspend fun resolve(url: String, isHd: Boolean = true): MediaResult = withContext(Dispatchers.IO) {
        val cleanUrl = extractTikTokUrl(url) ?: url
        withNetworkErrors {
            val targetUrl = resolveFinalUrl(cleanUrl)
            val payload = listOf(url, cleanUrl, targetUrl)
                .firstNotNullOfOrNull { localData[it]?.takeIf(::isSuccessPayload) }
                ?: fetch(url, isHd)

            val data = payload.data
            if (!isSuccessPayload(payload) || data == null) {
                throw IllegalStateException(
                    payload.msg ?: payload.error ?: payload.message ?: "Gagal mengambil data dari TikTok.",
                )
            }

            val sourceUrl = data.sourceUrl ?: cleanUrl
            val rawAuthor = data.author
            val username = rawAuthor?.uniqueId?.takeIf { it.isNotBlank() } ?: "tiktok"
            val id = getId(data)

            MediaResult(
                platform = "tiktok",
                title = getTitle(data),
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
                sourceUrl = sourceUrl,
                downloads = buildDownloads(data, sourceUrl, username, id),
            )
        }
    }

    /**
     * Uji satu kunci API ke endpoint dashboard TikWM lalu kembalikan info
     * paket/kuota. Dipakai tombol "Uji" di Pengaturan sebelum kunci disimpan.
     */
    suspend fun verifyApiKey(rawKey: String): TikwmAccountInfo = withContext(Dispatchers.IO) {
        val key = rawKey.trim()
        if (key.isEmpty()) {
            throw IllegalStateException("Kunci API masih kosong.")
        }

        val response = try {
            client.get(AppConfig.TIKTOK_DASHBOARD_INFO_ENDPOINT) {
                header("x-tikwmapi-key", key)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw IllegalStateException(
                e.message?.takeIf { it.isNotBlank() }
                    ?: "Tidak bisa terhubung ke TikWM. Periksa koneksi internet.",
            )
        }

        when (response.status.value) {
            401, 403 -> throw IllegalStateException(
                "Kunci API ditolak. Pastikan kunci disalin dengan benar dari dashboard.",
            )
            429 -> throw IllegalStateException(
                "Batas permintaan tercapai. Coba lagi beberapa saat lagi.",
            )
        }
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Server mengembalikan HTTP ${response.status.value}.")
        }

        val payload = try {
            response.body<TikwmAccountResponse>()
        } catch (_: Exception) {
            throw IllegalStateException("Respons server tidak dapat dibaca.")
        }

        when (payload.code) {
            1009 -> throw IllegalStateException("Kunci API belum dikirim. Periksa kembali kuncinya.")
            1010, 10401 -> throw IllegalStateException(
                "Kunci API tidak dikenali oleh server. Pastikan kunci dari dashboard disalin dengan benar.",
            )
            10429 -> throw IllegalStateException("Batas permintaan tercapai. Coba lagi nanti.")
            10430 -> throw IllegalStateException("Kuota API sudah habis.")
        }
        if (payload.code != null && payload.code != 0) {
            throw IllegalStateException(
                payload.msg?.takeIf { it.isNotBlank() }
                    ?: "Kunci API tidak valid (kode ${payload.code}).",
            )
        }

        val data = payload.data
            ?: throw IllegalStateException(payload.msg?.takeIf { it.isNotBlank() } ?: "Data akun tidak tersedia.")

        TikwmAccountInfo(
            username = data.username,
            planName = data.planName,
            quota = data.quota,
            usedQuota = data.usedQuota,
            quotaRemaining = data.quotaRemaining,
        )
    }

    private suspend fun requestTikwm(url: String, hd: String, apiKey: String) =
        client.get(AppConfig.TIKTOK_ENDPOINT) {
            parameter("url", url)
            parameter("hd", hd)
            header("x-tikwmapi-key", apiKey)
        }

    private fun isSuccessPayload(payload: TiktokResponse): Boolean =
        (payload.msg == "success" || payload.code == 0) && payload.data != null

    private inline fun <T> withNetworkErrors(block: () -> T): T = try {
        block()
    } catch (e: IllegalStateException) {
        throw e
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val isDebug = AppConfig.ISDEBUG
        if (e is TimeoutCancellationException ||
            e::class.simpleName?.contains("timeout", ignoreCase = true) == true
        ) {
            throw IllegalStateException("Permintaan terlalu lama dan dihentikan. Coba lagi.")
        }
        if (isDebug) {
            throw IllegalStateException(e.message ?: "Gagal terhubung ke server. Periksa koneksi internet.")
        } else {
            val msg = e.message
            val ignore = listOf("api", "tikwm")
            if (msg == null || ignore.any { msg.contains(it, ignoreCase = true) }) {
                throw IllegalStateException("Gagal terhubung ke server. Periksa koneksi internet.")
            } else {
                throw IllegalStateException(e.message ?: "Gagal terhubung ke server. Periksa koneksi internet.")
            }
        }
    }

    private fun buildDownloads(data: TiktokData, sourceUrl: String, username: String, id: String): List<DownloadOption> =
        buildList {
            fun add(
                label: String,
                sublabel: String,
                rawUrl: String?,
                variant: String?,
                extension: String,
                type: DownloadType,
                accent: Boolean = false,
            ) {
                val safe = Format.safeUrl(rawUrl) ?: return
                add(
                    DownloadOption(
                        platform = "TIKTOK",
                        label = label,
                        sublabel = sublabel,
                        url = safe,
                        sourceUrl = sourceUrl,
                        filename = FileName.build(
                            platform = "tiktok",
                            author = username,
                            title = getTitle(data),
                            variant = variant,
                            extension = extension,
                        ),
                        type = type,
                        accent = accent,
                    )
                )
            }

            // Postingan slide / photo mode: unduh setiap foto, bukan video.
            val photos = data.images.orEmpty().mapNotNull { Format.safeUrl(it) }
            if (photos.isNotEmpty()) {
                photos.forEachIndexed { index, photoUrl ->
                    add(
                        label = "Foto ${index + 1}",
                        sublabel = "Slide ${index + 1} dari ${photos.size}",
                        rawUrl = photoUrl,
                        variant = "foto-${index + 1}",
                        extension = "jpg",
                        type = DownloadType.IMAGE,
                        accent = index == 0,
                    )
                }

                // Foto live menyertakan klip video pendek di posisi yang sama.
                data.liveImages.orEmpty().forEachIndexed { index, liveUrl ->
                    add(
                        label = "Live ${index + 1}",
                        sublabel = "Video foto live",
                        rawUrl = liveUrl,
                        variant = "live-${index + 1}",
                        extension = "mp4",
                        type = DownloadType.VIDEO,
                    )
                }
            } else {
                add("HD", "Tanpa watermark", data.hdplay, "hd", "mp4", DownloadType.VIDEO, accent = true)
                add("SD", "Tanpa watermark", data.play, "sd", "mp4", DownloadType.VIDEO)
                add("Video", "Dengan watermark", data.wmplay, "wm", "mp4", DownloadType.VIDEO)
            }

            add("Audio", "MP3", data.music ?: data.musicInfo?.play, null, "mp3", DownloadType.AUDIO)
        }

    fun getId(data: TiktokData?): String {
        val id = data?.id?.takeIf { it.isNotBlank() }
            ?: data?.awemeId?.takeIf { it.isNotBlank() }
        return id ?: System.currentTimeMillis().toString()
    }

    fun getTitle(data: TiktokData?): String {
        return data?.title?.takeIf { it.isNotBlank() } ?: "TikTok ${System.currentTimeMillis().toString()}"
    }

    fun extractTikTokUrl(input: String): String? {
            if (input.isBlank()) return null
            val URL_REGEX = Regex("""https?://[^\s]+""")
            val matches = URL_REGEX.findAll(input)
            for (m in matches) {
                val cleanUrl = m.value.trim().trimEnd('.', ',', ')', ']', '}', '"', '\'', ';', ':')
                val lower = cleanUrl.lowercase()
                if (
                    lower.contains("tiktok.com") ||
                    lower.contains("tt.site") ||
                    lower.contains("tiktokv.com") ||
                    lower.contains("douyin.com")
                ) {
                    return cleanUrl
                }
            }
            // Dukung jika pengguna menyalin link tanpa awalan https://
            val fallbackRegex = Regex("""(?i)\b(?:www\.|vt\.|vm\.|v\.)?(?:tiktok\.com|tt\.site|tiktokv\.com|douyin\.com)/[^\s]+""")
            val fallbackMatch = fallbackRegex.find(input)?.value?.trim()?.trimEnd('.', ',', ')', ']', '}', '"', '\'', ';', ':')
            if (fallbackMatch != null) {
                return if (fallbackMatch.startsWith("http://") || fallbackMatch.startsWith("https://")) {
                    fallbackMatch
                } else {
                    "https://$fallbackMatch"
                }
            }
            return null
    }

    fun containsTikTokUrl(input: String): Boolean {
            return extractTikTokUrl(input) != null
    }
}
