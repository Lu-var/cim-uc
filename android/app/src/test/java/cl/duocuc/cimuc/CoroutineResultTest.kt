package cl.duocuc.cimuc

import cl.duocuc.cimuc.viewmodel.runCatchingCancellable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoroutineResultTest {
    @Test
    fun conservaErroresComoResultado() = runTest {
        val result = runCatchingCancellable<String> { throw IllegalStateException("fallo") }
        assertEquals("fallo", result.exceptionOrNull()?.message)
    }

    @Test
    fun propagaCancelacionDelViewModel() = runTest {
        val job = launch {
            runCatchingCancellable<String> { throw CancellationException("cancelada") }
        }
        job.join()
        assertTrue(job.isCancelled)
    }
}
