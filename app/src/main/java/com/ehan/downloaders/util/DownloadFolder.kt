package com.ehan.downloaders.util

/**
 * Aturan penamaan folder penyimpanan unduhan.
 *
 * Nilai yang disimpan selalu berupa path relatif di dalam folder `Download`
 * sistem, misalnya `Downloaders` atau `Downloaders/TikTok`. Path absolut,
 * segmen `..`, dan karakter yang tidak aman untuk nama folder akan dibuang
 * agar unduhan tidak bisa keluar dari folder Download.
 */
object DownloadFolder {

    const val DEFAULT = "Downloaders"
    const val MAX_DEPTH = 3
    const val MAX_SEGMENT_LENGTH = 40
    const val MAX_LENGTH = 100

    private val ILLEGAL_CHARS = Regex("""[^\p{L}\p{N} ._-]+""")
    private val MULTIPLE_SPACES = Regex("""\s+""")

    /** Path relatif yang aman dipakai di MediaStore/file system. */
    fun normalize(raw: String?): String {
        val segments = (raw ?: "")
            .replace('\\', '/')
            .split('/')
            .asSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && it != "." && it != ".." }
            .map(::sanitizeSegment)
            .filter { it.isNotEmpty() }
            .take(MAX_DEPTH)
            .toList()

        val joined = segments.joinToString("/")
            .take(MAX_LENGTH)
            .trim('/', ' ')

        return joined.ifBlank { DEFAULT }
    }

    /** True bila [raw] sudah sama dengan bentuk normalnya. */
    fun isNormalized(raw: String?): Boolean = normalize(raw) == raw

    private fun sanitizeSegment(value: String): String = value
        .replace(ILLEGAL_CHARS, "_")
        .replace(MULTIPLE_SPACES, " ")
        .trim(' ', '.', '-', '_')
        .take(MAX_SEGMENT_LENGTH)
        .trim(' ', '.', '-', '_')
        .takeUnless { it == "." || it == ".." }
        .orEmpty()
}
