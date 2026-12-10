package com.ehan.downloaders.data

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class TikwmResponseTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun kode_error_akun_dibaca_sebagai_angka() {
        val response = json.decodeFromString<TikwmAccountResponse>(
            """{"code":1010,"msg":"Invalid API key","data":null}""",
        )

        assertEquals(1010, response.code)
    }

    @Test
    fun kode_error_berupa_string_tetap_dibaca() {
        val response = json.decodeFromString<TiktokResponse>(
            """{"code":"10401","message":"Invalid API key in request"}""",
        )

        assertEquals(10401, response.code)
        assertEquals("Invalid API key in request", response.message)
    }

    @Test
    fun info_akun_membaca_paket_dan_kuota() {
        val response = json.decodeFromString<TikwmAccountResponse>(
            """
            {
              "code": 0,
              "msg": "ok",
              "data": {
                "username": "contoh",
                "plan_name": "BASIC",
                "quota": 1000,
                "used_quota": 109,
                "quota_remaining": 891
              }
            }
            """.trimIndent(),
        )

        val data = response.data
        assertNotNull(data)
        assertEquals("contoh", data?.username)
        assertEquals("BASIC", data?.planName)
        assertEquals(1000L, data?.quota)
        assertEquals(109L, data?.usedQuota)
        assertEquals(891L, data?.quotaRemaining)
    }
}
