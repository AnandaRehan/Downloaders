package com.ehan.downloaders.download

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred

/**
 * Gerbang antrean dengan batas konkurensi yang bisa diubah saat aplikasi
 * berjalan. Berbeda dengan `Semaphore`, jumlah slot dapat dinaikkan atau
 * diturunkan tanpa membuat ulang antrean.
 */
internal class ConcurrencyGate(initialLimit: Int) {

    private class Waiter {
        val deferred = CompletableDeferred<Unit>()
        var granted = false
    }

    private val lock = Any()
    private var limit = initialLimit.coerceAtLeast(1)
    private var active = 0
    private val waiters = ArrayDeque<Waiter>()

    suspend fun <T> withPermit(block: suspend () -> T): T {
        acquire()
        try {
            return block()
        } finally {
            release()
        }
    }

    /** Ubah batas; slot yang baru tersedia langsung diberikan ke antrean. */
    fun setLimit(newLimit: Int) {
        val wake = synchronized(lock) {
            limit = newLimit.coerceAtLeast(1)
            fillLocked()
        }
        wake.forEach { it.complete(Unit) }
    }

    private suspend fun acquire() {
        val waiter = synchronized(lock) {
            if (active < limit) {
                active++
                null
            } else {
                Waiter().also { waiters.addLast(it) }
            }
        } ?: return

        try {
            waiter.deferred.await()
        } catch (e: CancellationException) {
            val wake = synchronized(lock) {
                if (waiter.granted) {
                    // Slot sudah diberikan tetapi tugas batal sebelum sempat jalan.
                    active--
                    fillLocked()
                } else {
                    waiters.remove(waiter)
                    emptyList()
                }
            }
            wake.forEach { it.complete(Unit) }
            throw e
        }
    }

    private fun release() {
        val wake = synchronized(lock) {
            if (active > 0) active--
            fillLocked()
        }
        wake.forEach { it.complete(Unit) }
    }

    /** Harus dipanggil sambil memegang [lock]. */
    private fun fillLocked(): List<CompletableDeferred<Unit>> {
        val wake = mutableListOf<CompletableDeferred<Unit>>()
        while (active < limit) {
            val waiter = waiters.removeFirstOrNull() ?: break
            waiter.granted = true
            active++
            wake += waiter.deferred
        }
        return wake
    }
}
