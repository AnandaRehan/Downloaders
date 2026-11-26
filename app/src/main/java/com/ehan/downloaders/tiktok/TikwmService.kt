package com.ehan.downloaders.tiktok

import android.content.Context
import com.ehan.downloaders.Downloaders
import com.ehan.downloaders.BuildConfig
import com.ehan.downloaders.data.UraiDataModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max

class TikwmService {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val api: TikwmApi = Retrofit.Builder()
        .baseUrl("https://api.tikwmapi.com/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(TikwmApi::class.java)

    /**
     * Menyelesaikan redirect untuk shortlink seperti tt.site atau vt.tiktok.com
     * agar mendapatkan full URL TikTok standar jika diperlukan oleh backend TikWM.
     */

     suspend fun resolveFinalUrl(url: String): String {
            val lower = url.lowercase()
            if (!lower.contains("tt.site") && !lower.contains("vt.tiktok.com") && !lower.contains("vm.tiktok.com")) {
                return url
            }
            return withContext(Dispatchers.IO) {
                try {
                    val request = Request.Builder()
                        .url(url)
                        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                        .build()
                    okHttpClient.newCall(request).execute().use { response ->
                        val finalUrl = response.request.url.toString()
                        if (finalUrl.isNotBlank()) finalUrl else url
                    }
                } catch (_: Exception) {
                        url
                }
            }
     }

    /**
     * Mengambil data TikTok dari API dan langsung mengirimkannya via `sock.sendMessage`
     * ala @WhiskeySockets/baileys:
     * - Nama file Video: ("hd" atau "sd") + "-" + (data.id ?: data.aweme_id ?: timestamp) + ".mp4"
     * - Nama file Audio: (data.music_info.id ?: timestamp) + ".mp3"
     * - Nama file Gambar/Slide: "img-" + baseId + (-slideN) + ".jpg"
     */
    fun uraiDataTiktok(
        dataTiktok: TikwmData
    ): UraiDataModel {
        val id: String = resolveMediaId(dataTiktok)
        val desc: String = dataTiktok.title ?: "DESC"
        val videoUrl: String = dataTiktok.play ?: "videoUrl"
        val videoUrlHd: String = dataTiktok.hdplay ?: "videoUrlHd"

        return UraiDataModel(
            id = id,
            desc = desc,
            videoUrl = videoUrl,
            videoUrlHd = videoUrlHd
        )
    }
    suspend fun fetchTikTok(
        url: String,
        hd: String = "1",
       // apikey: String? = null,
        onError: (String) -> Unit
    ): TikwmData {
       /** val cleanUrl = extractTikTokUrl(urlMentah)
        if (cleanUrl == null) {
            sock.sendMessage(
                jid = jid,
                content = BotMessageContent(
                    text = """
                        ❌ URL TikTok tidak valid.

                        Contoh penggunaan:
                        • /tiktok https://vt.tiktok.com/ZSxxxxxx/
                        • /tiktok https://www.tt.site/t/ZSbEW9ejA/
                    """.trimIndent(),
                    buttons = listOf(
                        BotButton(
                            buttonId = "/menu",
                            buttonText = ButtonText("📋 Menu Utama"),
                            type = BotButton.TYPE_REPLY
                        )
                    )
                ),
                options = options
            )
            return
        }*/

        val targetUrl = resolveFinalUrl(url)

        val apiKey = getActiveApiKey()
        val isPlaceholderKey = apiKey.isBlank()

        try {
            var response = api.fetchTikTok(
                url = targetUrl,
                hd = hd,
                apiKey = apiKey
            )

            if (!response.isSuccessful && targetUrl != url) {
                val fallbackResponse = api.fetchTikTok(
                    url = url,
                    hd = hd,
                    apiKey = apiKey
                )
                if (fallbackResponse.isSuccessful) {
                    response = fallbackResponse
                }
            }

            if (!response.isSuccessful) {
                val keyHint = if (isPlaceholderKey) {
                    "\n\n💡 API Key belum diatur! Ketik langsung di chat:\n/apikey <KEY_TIKWM_ANDA>"
                } else {
                    ""
                }
                onError("❌ HTTP ${response.code()}: ${response.message()}$keyHint")
                return TikwmData()
            }

            val hasil = response.body()
            if (hasil == null || hasil.msg != "success" || hasil.data == null) {
                val errDetail = hasil?.error ?: hasil?.msg ?: "Unknown error"
                val keyHint = if (isPlaceholderKey) {
                    "\n\n💡 Ketik di chat:\n/apikey <KEY_TIKWM_ANDA>\nuntuk memasang API key."
                } else {
                    ""
                }
                onError("❌ Gagal mengambil data TikTok: $errDetail$keyHint")
                return TikwmData()
            }

            return hasil.data
        } catch (e: Exception) {
             onError("❌ Gagal menghubungi server TikTok Downloader: ${e.message ?: "Unknown error"}")
             return TikwmData()
        }
    }

    fun buildTikTokCaption(data: TikwmData): String {
        val authorNickname = data.author?.nickname?.takeIf { it.isNotBlank() } ?: "Unknown"
        val authorUsername = data.author?.uniqueId?.takeIf { it.isNotBlank() }?.let { "(@$it)" } ?: ""
        val kreator = "$authorNickname $authorUsername".trim()

        val region = data.region?.takeIf { it.isNotBlank() } ?: "-"
        val durasi = when {
            (data.duration ?: 0) > 0 -> "${data.duration} detik"
            !data.images.isNullOrEmpty() -> "${data.images.size} slide"
            else -> "0 detik"
        }
        val dibuatKapan = formatCreateTime(data.createTime)
        val captionJudul = data.title?.takeIf { it.isNotBlank() }
            ?: data.contentDesc?.joinToString(" ")?.takeIf { it.isNotBlank() }
            ?: "-"

        return """
            👤 Kreator : $kreator
            🌍 Region : $region
            ⏱️ Durasi : $durasi
            📅 Dibuat : $dibuatKapan

            📝 Caption :
            ${captionJudul.trim()}
        """.trimIndent()
    }

    companion object {
        private const val PREFS_NAME = "tikwm_config_prefs"
        private const val KEY_CUSTOM_API_KEY = "custom_tikwm_api_key"
        private var inMemoryKey: String? = null

        private val URL_REGEX = Regex("""https?://[^\s]+""")

        /**
         * Resolusi ID media: data.id -> data.aweme_id -> System.currentTimeMillis()
         */
        fun resolveMediaId(data: TikwmData): String {
            return data.id?.trim()?.takeIf { it.isNotEmpty() }
                ?: data.awemeId?.trim()?.takeIf { it.isNotEmpty() }
                ?: System.currentTimeMillis().toString()
        }

        /**
         * Resolusi nama file audio: (data.music_info.id ?: System.currentTimeMillis()) + ".mp3"
         */
        fun resolveAudioFileName(data: TikwmData): String {
            val musicId = data.musicInfo?.id?.trim()?.takeIf { it.isNotEmpty() }
                ?: System.currentTimeMillis().toString()
            return "$musicId.mp3"
        }

        /**
         * Contoh output: "Rabu, 21 Januari  pukul 23.34.42"
         */
        fun formatCreateTime(epochSeconds: Long?): String {
            if (epochSeconds == null || epochSeconds <= 0L) return "-"
            val date = Date(epochSeconds * 1000L)
            val localeId = Locale.Builder()
                .setLanguage("id")
                .setRegion("ID")
                .build()
            // Locale.forLanguageTag("id-ID")
            val hari = SimpleDateFormat("EEEE", localeId).format(date)
            val tanggalBulan = SimpleDateFormat("d MMMM", localeId).format(date)
            val pukul = SimpleDateFormat("HH.mm.ss", localeId).format(date)
            return "$hari, $tanggalBulan  pukul $pukul"
        }

        fun saveCustomApiKey(newKey: String) {
            val clean = newKey.trim()
            inMemoryKey = clean
            try {
                val prefs = Downloaders.instance.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                prefs.edit().putString(KEY_CUSTOM_API_KEY, clean).apply()
            } catch (_: Exception) {
            }
        }

        fun getActiveApiKey(): String {
            val savedKey = try {
                val prefs = Downloaders.instance.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                prefs.getString(KEY_CUSTOM_API_KEY, null)?.trim()
            } catch (_: Exception) {
                inMemoryKey
            }

            if (!savedKey.isNullOrEmpty()) {
                return savedKey
            }

            val buildConfigKey = BuildConfig.TIKWM_API_KEY.trim()
            return if (buildConfigKey.isNotEmpty() && buildConfigKey != "YOUR_TIKWM_API_KEY") {
                buildConfigKey
            } else {
                ""
            }
        }

        fun extractTikTokUrl(input: String): String? {
            if (input.isBlank()) return null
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
}