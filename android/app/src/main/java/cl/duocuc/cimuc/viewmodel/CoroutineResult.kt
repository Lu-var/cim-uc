package cl.duocuc.cimuc.viewmodel

import kotlinx.coroutines.CancellationException

/** Convierte fallas de I/O en Result sin tragarse la cancelación del ViewModel. */
internal suspend fun <T> runCatchingCancellable(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (exception: Exception) {
    Result.failure(exception)
}
