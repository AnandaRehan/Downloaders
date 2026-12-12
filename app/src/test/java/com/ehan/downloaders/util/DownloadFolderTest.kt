package com.ehan.downloaders.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadFolderTest {

    @Test
    fun kosong_memakai_folder_default() {
        assertEquals("Downloaders", DownloadFolder.normalize(null))
        assertEquals("Downloaders", DownloadFolder.normalize(""))
        assertEquals("Downloaders", DownloadFolder.normalize("  /  "))
    }

    @Test
    fun slash_di_awal_akhir_dan_ganda_dirapikan() {
        assertEquals(
            "Downloaders/TikTok",
            DownloadFolder.normalize("/Downloaders//TikTok/"),
        )
        assertEquals(
            "Downloaders/TikTok",
            DownloadFolder.normalize("""Downloaders\TikTok"""),
        )
    }

    @Test
    fun tidak_bisa_keluar_dari_folder_download() {
        assertEquals("etc/passwd", DownloadFolder.normalize("../../etc/passwd"))
        assertEquals("Downloaders/TikTok", DownloadFolder.normalize("Downloaders/../TikTok"))
        assertEquals("Downloaders", DownloadFolder.normalize("/../.."))
    }

    @Test
    fun karakter_tidak_aman_diganti() {
        assertEquals(
            "Video_ TikTok",
            DownloadFolder.normalize("Video: TikTok?"),
        )
    }

    @Test
    fun kedalaman_dan_panjang_dibatasi() {
        assertEquals("A/B/C", DownloadFolder.normalize("A/B/C/D/E"))

        val longSegment = "x".repeat(120)
        val normalized = DownloadFolder.normalize(longSegment)
        assertEquals(DownloadFolder.MAX_SEGMENT_LENGTH, normalized.length)
        assertTrue(normalized.length <= DownloadFolder.MAX_LENGTH)
    }

    @Test
    fun titik_di_tepi_segmen_dibuang() {
        assertEquals("hidden/Downloaders", DownloadFolder.normalize(".hidden/..Downloaders.."))
    }
}
