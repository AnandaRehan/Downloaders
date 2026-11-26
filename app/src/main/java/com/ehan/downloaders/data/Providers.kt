package com.ehan.downloaders.data

import com.ehan.downloaders.model.ProviderInfo
import java.net.URI

/** Daftar platform, mirror dari array `providers` di providers.js. */
object Providers {
    val list: List<ProviderInfo> = listOf(
        ProviderInfo("tiktok", "TikTok", 0xFF22D3EE, listOf("tiktok.com"), true),
        ProviderInfo("instagram", "Instagram", 0xFFE1306C, listOf("instagram.com"), false),
        ProviderInfo("youtube", "YouTube", 0xFFFF7171, listOf("youtube.com", "youtu.be"), false),
        ProviderInfo("facebook", "Facebook", 0xFF60A5FA, listOf("facebook.com", "fb.watch"), false),
        ProviderInfo("x", "X", 0xFFE2E8F0, listOf("x.com", "twitter.com"), false),
        ProviderInfo("spotify", "Spotify", 0xFF22C55E, listOf("spotify.com"), false),
    )

    fun get(id: String): ProviderInfo? = list.find { it.id == id }

    fun detect(rawUrl: String): ProviderInfo? {
        val host = try {
            URI.create(rawUrl.trim()).host?.lowercase() ?: return null
        } catch (e: Exception) {
            return null
        }

        return list.find { provider ->
            provider.domains.any { domain -> host == domain || host.endsWith(".$domain") }
        }
    }
}