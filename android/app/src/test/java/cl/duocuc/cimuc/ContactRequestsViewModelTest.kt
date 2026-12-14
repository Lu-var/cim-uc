package cl.duocuc.cimuc

import cl.duocuc.cimuc.data.repository.ContactoRepository
import cl.duocuc.cimuc.viewmodel.ContactRequestsViewModel
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ContactRequestsViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun backendSinConexionMuestraErrorEnListaDeSolicitudes() = runTest {
        val repository = object : ContactoRepository() {
            override suspend fun getRemoteSolicitudes() = throw IOException("sin conexión")
        }
        val viewModel = ContactRequestsViewModel(repository)

        viewModel.load()
        advanceUntilIdle()

        assertEquals("No se pudo conectar al backend. Revisa que esté disponible.", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
