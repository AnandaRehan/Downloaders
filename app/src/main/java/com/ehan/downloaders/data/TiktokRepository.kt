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
import io.ktor.client.request.header
import io.ktor.client.statement.request
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.HttpRedirect
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess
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

/**
{"code":0,"msg":"success","processed_time":0.9558,"data":{"aweme_id":"v14025g50000dc2jeq7og65np6l87s8g","id":"7711631296107203847","region":"ID","title":"Mau deploy website tanpa biaya? Kenali lima layanan hosting gratis beserta kelebihan dan batasannya, mulai dari website statis hingga aplikasi berbasis PHP. #HostingGratis #WebDevelopment #Cloudflare #Vercel #Developer","content_desc":["Mau deploy website tanpa biaya? Kenali lima layanan hosting gratis beserta kelebihan dan batasannya, mulai dari website statis hingga aplikasi berbasis PHP.","","#HostingGratis #WebDevelopment #Cloudflare #Vercel #Developer"],"cover":"https:\/\/p19-common-sign.tiktokcdn-us.com\/tos-alisg-p-0037\/oUAM8KjfrWEsAoD3EeDF5fFmA8wCAAsEaoNAIE~tplv-tiktokx-cropcenter-q:300:400:q70.jpeg?dr=8596&refresh_token=b0f6726d&x-expires=1795791600&x-signature=h%2Fo4srGesRVmgbSTgUX43U1cnTI%3D&t=bacd0480&ps=933b5bde&shp=d05b14bd&shcp=1d1a97fc&idc=useast5&sc=cover&biz_tag=tt_video&s=AWEME_DETAIL","ai_dynamic_cover":"https:\/\/p19-common-sign.tiktokcdn-us.com\/tos-alisg-p-0037\/oUAM8KjfrWEsAoD3EeDF5fFmA8wCAAsEaoNAIE~tplv-tiktokx-origin.image?dr=8606&refresh_token=8370fcc3&x-expires=1795791600&x-signature=yBImXlVqdsfEXIW7KDm42hBorik%3D&t=bacd0480&ps=4f5296ae&shp=d05b14bd&shcp=1d1a97fc&idc=useast5&biz_tag=tt_video&s=AWEME_DETAIL&sc=dynamic_cover","origin_cover":"https:\/\/p19-common-sign.tiktokcdn-us.com\/tos-alisg-p-0037\/o0bTrBQvdBDHgUAoQQQCBe1KiUF7VB4EHBOkfT~tplv-tiktokx-shrink-aq:360:360:q75.webp?dr=11731&refresh_token=012d1409&x-expires=1795791600&x-signature=NCA7x3xHI%2BxXvbCRB%2B97HYDWmpE%3D&t=bacd0480&ps=d97f9a4f&shp=d05b14bd&shcp=1d1a97fc&idc=useast5&biz_tag=tt_video&s=AWEME_DETAIL&sc=feed_cover","duration":171,"play":"https:\/\/v16m.tiktokcdn-us.com\/b421dd54054be88283a6a8ec47a82520\/6b089e83\/video\/tos\/alisg\/tos-alisg-pve-0037\/oo6IfADBib4BfFVUrk4odgUCgQEKB1jIKUvTEH\/?a=1233&bti=OUBzOTg7QGo6OjZAL3AjLTAzYCMxNDNg&&bt=245&ft=nF.Th0sq17TvjSDXYSxRK~Lsb6~OJ5lRpsnzXtG&mime_type=video_mp4&rc=OWQzNTc2NGZpaDQzZDhkOUBpanY7OXE5cnRtZjMzODgzNEAyNjA0L2NgNTQxXzQ1NDFhYSM1NGltMmQ0Yi9hLS1kLzFzcw%3D%3D&vvpl=1&l=20261126150008AF2C6D8D8753EC07C1B3&btag=e00090000","wmplay":"https:\/\/api16-normal-useast5.tiktokv.us\/aweme\/v1\/play\/?video_id=v14025g50000dc2jeq7og65np6l87s8g&line=0&watermark=0&logo_name=tiktok_m&source=AWEME_DETAIL&file_id=d64a758a70b14e7f8cc1f32472309a56&item_id=7711631296107203847&signaturev3=dmlkZW9faWQ7ZmlsZV9pZDtpdGVtX2lkLjZkOTFjMGYwM2MzOGI4YmU2MGM2NzZlZTQ3YmU4MDky&shp=d05b14bd&shcp=-","hdplay":"https:\/\/v16.tokcdn.com\/03fe5d73cbabff2ad59288c0724a7883\/6b04d380\/7711631296107203847_original.mp4","size":5414796,"wm_size":5414796,"hd_size":31061703,"music":"https:\/\/v16-ies-music.tiktokcdn-us.com\/30b9eb56ae2547b682a760e244f51cd8\/6b118550\/video\/tos\/alisg\/tos-alisg-v-27dcd7\/okCGQesYQDaDeFlkAeAoNfE3FQJmAgF8MCPBFQ\/?a=583965&bti=OUBzOTg7QGo6OjZAL3AjLTAzYCMxNDNg&&bt=125&ft=nk.4i0sq17TvjSDXYSxRK~Lsb6~OJ5lRpsnzXtG&mime_type=audio_mpeg&rc=OjQ4OTY0O2Y2ZDhmOmY4PEBpamdkO3g5cnFtZjMzODU8NEAxNl8wYzZhXzQxNmIyLzNiYSMtY2ItMmRrYy9hLS1kMS1zcw%3D%3D&vvpl=1&l=20261126150008AF2C6D8D8753EC07C1B3&btag=e00090000&shp=d05b14bd&shcp=-","music_info":{"id":"7711631408297364232","title":"original sound - alieee27_","play":"https:\/\/v16-ies-music.tiktokcdn-us.com\/30b9eb56ae2547b682a760e244f51cd8\/6b118550\/video\/tos\/alisg\/tos-alisg-v-27dcd7\/okCGQesYQDaDeFlkAeAoNfE3FQJmAgF8MCPBFQ\/?a=583965&bti=OUBzOTg7QGo6OjZAL3AjLTAzYCMxNDNg&&bt=125&ft=nk.4i0sq17TvjSDXYSxRK~Lsb6~OJ5lRpsnzXtG&mime_type=audio_mpeg&rc=OjQ4OTY0O2Y2ZDhmOmY4PEBpamdkO3g5cnFtZjMzODU8NEAxNl8wYzZhXzQxNmIyLzNiYSMtY2ItMmRrYy9hLS1kMS1zcw%3D%3D&vvpl=1&l=20261126150008AF2C6D8D8753EC07C1B3&btag=e00090000&shp=d05b14bd&shcp=-","cover":"https:\/\/p16-common-sign.tiktokcdn-us.com\/tos-alisg-avt-0068\/65c222b5c10e8c1fa0a2e11d90723f90~tplv-tiktokx-cropcenter-q:1080:1080:q70.jpeg?dr=8837&refresh_token=f97df19a&x-expires=1795791600&x-signature=hoOwMG481KTpWFSOD7feVfXLL18%3D&t=223449c4&ps=87d6e48a&shp=d05b14bd&shcp=1d1a97fc&idc=useast5&sc=avatar&s=AWEME_DETAIL","author":"K1NZETTT","original":true,"duration":172,"album":"","create_time":1795504107},"play_count":22472,"digg_count":2772,"comment_count":19,"share_count":296,"download_count":52,"collect_count":2298,"create_time":1795504089,"anchors":null,"anchors_extras":"","is_ad":false,"commerce_info":{"adv_promotable":false,"auction_ad_invited":false,"branded_content_type":0,"is_diversion_ad":0,"organic_log_extra":"{\"req_id\":\"20261126150008AF2C6D8D8753EC07C1B3\"}","with_comment_filter_words":false},"commercial_video_info":"","item_comment_settings":0,"mentioned_users":"","author":{"id":"6947240048165356546","unique_id":"alieee27_","nickname":"K1NZETTT","avatar":"https:\/\/p19-common-sign.tiktokcdn-us.com\/tos-alisg-avt-0068\/65c222b5c10e8c1fa0a2e11d90723f90~tplv-tiktokx-cropcenter-q:300:300:q70.jpeg?dr=8834&refresh_token=beca7196&x-expires=1795791600&x-signature=WdLe01cLeujOaeXspFlEmPgOsOY%3D&t=223449c4&ps=87d6e48a&shp=d05b14bd&shcp=1d1a97fc&idc=useast5&sc=avatar&s=AWEME_DETAIL"},"is_nff_or_nr":false}}

*/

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
        followRedirects = true
        install(HttpRedirect) {
            allowHttpsDowngrade = true // Mengizinkan redirect lintas protokol (HTTPS -> HTTP maupun HTTP -> HTTPS)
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

    suspend fun resolve(url: String): MediaResult = withContext(Dispatchers.IO) {
        val cleanUrl: String = extractTikTokUrl(url) ?: url
        val apiKey = AppConfig.TIKTOK_API_KEY.trim()
        if (apiKey.isEmpty()) {
            throw IllegalStateException(
                "API key TikTok belum diisi. Buka AppConfig.kt, isi TIKTOK_API_KEY, lalu jalankan ulang aplikasi.",
            )
        }

        val targetUrl: String = resolveFinalUrl(cleanUrl)
        try {
            var _payload: TiktokResponse = localData[url] ?: localData[cleanUrl] ?: localData[targetUrl] ?: TiktokResponse()
            if ((_payload.msg != "success" && _payload.code != 0) || _payload.data == null) {
            var _response = client.get(AppConfig.TIKTOK_ENDPOINT) {
                parameter("url", targetUrl)
                parameter("hd", "1")
                header("x-tikwmapi-key", apiKey)
            }

            if (targetUrl != cleanUrl && !_response.status.isSuccess()) {
                val fallbackResponse = client.get(AppConfig.TIKTOK_ENDPOINT) {
                    parameter("url", cleanUrl)
                    parameter("hd", "1")
                    header("x-tikwmapi-key", apiKey)
                }
                if (fallbackResponse.status.isSuccess()) {
                    _response = fallbackResponse
                }
            }

            val response = _response

            val status = response.status.value
            when (status) {
                401, 403 -> throw IllegalStateException(
                    "API key ditolak. Periksa kembali AppConfig.TIKTOK_API_KEY.",
                )
                !in 200..299 -> throw IllegalStateException("Server menolak permintaan (HTTP $status).")
            }
            _payload = response.body()
            }
            val payload: TiktokResponse = _payload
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
