package com.ehan.downloaders.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FileNameTest {

    @Test
    fun build_menggabungkan_komponen_dengan_benar() {
        assertEquals(
            "123-tiktok-user-hd.mp4",
            FileName.build("tiktok", author = "user", title = "123", variant = "hd", extension = "mp4"),
        )
    }

    @Test
    fun build_melewati_komponen_kosong() {
        assertEquals(
            "123-tiktok-foto-1.jpg",
            FileName.build("tiktok", author = null, title = "123", variant = "foto-1", extension = "jpg"),
        )
    }

    @Test
    fun build_tidak_menggandakan_ekstensi() {
        assertEquals(
            "123-tiktok-hd.mp4",
            FileName.build("tiktok", title = "123", variant = "hd", extension = ".mp4"),
        )
    }

    @Test
    fun build_menghapus_karakter_terlarang() {
        assertEquals(
            "123-tiktok-user_1-hd.mp4",
            FileName.build("tiktok", author = "user/1", title = "123", variant = "hd", extension = "mp4"),
        )
    }

    @Test
    fun cleanFileName_memberi_nama_cadangan_saat_kosong() {
        val name = FileName.cleanFileName("  ")
        assertTrue(name.startsWith("downloaders-"))
    }

    @Test
    fun withExtension_menambahkan_ekstensi_jika_belum_ada() {
        assertEquals("video.mp4", FileName.withExtension("video", "mp4"))
        assertEquals("video.mp4", FileName.withExtension("video.mp4", "mp4"))
    }
}
