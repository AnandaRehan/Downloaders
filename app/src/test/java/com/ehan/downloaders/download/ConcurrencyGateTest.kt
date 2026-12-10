package com.ehan.downloaders.download

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConcurrencyGateTest {

    @Test
    fun limit_satu_menjalankan_tugas_secara_berurutan() = runBlocking {
        withTimeout(10_000) {
            val gate = ConcurrencyGate(1)
            val firstStarted = CompletableDeferred<Unit>()
            val releaseFirst = CompletableDeferred<Unit>()
            val secondStarted = CompletableDeferred<Unit>()

            val first = launch {
                gate.withPermit {
                    firstStarted.complete(Unit)
                    releaseFirst.await()
                }
            }
            firstStarted.await()

            val second = launch {
                gate.withPermit { secondStarted.complete(Unit) }
            }
            delay(100)
            assertFalse(secondStarted.isCompleted)

            releaseFirst.complete(Unit)
            secondStarted.await()
            first.join()
            second.join()
        }
    }

    @Test
    fun menaikkan_batas_langsung_menjalankan_antrean() = runBlocking {
        withTimeout(10_000) {
            val gate = ConcurrencyGate(1)
            val firstStarted = CompletableDeferred<Unit>()
            val releaseFirst = CompletableDeferred<Unit>()
            val secondStarted = CompletableDeferred<Unit>()

            val first = launch {
                gate.withPermit {
                    firstStarted.complete(Unit)
                    releaseFirst.await()
                }
            }
            firstStarted.await()

            val second = launch {
                gate.withPermit { secondStarted.complete(Unit) }
            }
            delay(100)
            assertFalse(secondStarted.isCompleted)

            gate.setLimit(2)
            secondStarted.await()

            releaseFirst.complete(Unit)
            first.join()
            second.join()
        }
    }

    @Test
    fun membatalkan_antrean_tidak_menghabiskan_slot() = runBlocking {
        withTimeout(10_000) {
            val gate = ConcurrencyGate(1)
            val firstStarted = CompletableDeferred<Unit>()
            val releaseFirst = CompletableDeferred<Unit>()
            val canceledStarted = CompletableDeferred<Unit>()
            val nextStarted = CompletableDeferred<Unit>()

            val first = launch {
                gate.withPermit {
                    firstStarted.complete(Unit)
                    releaseFirst.await()
                }
            }
            firstStarted.await()

            val canceled = launch {
                gate.withPermit { canceledStarted.complete(Unit) }
            }
            delay(100)
            canceled.cancelAndJoin()
            assertTrue(canceled.isCancelled)
            assertFalse(canceledStarted.isCompleted)

            val next = launch {
                gate.withPermit { nextStarted.complete(Unit) }
            }
            releaseFirst.complete(Unit)
            nextStarted.await()
            first.join()
            next.join()
        }
    }
}
