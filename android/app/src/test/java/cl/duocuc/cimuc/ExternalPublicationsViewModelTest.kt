package cl.duocuc.cimuc

import cl.duocuc.cimuc.data.remote.CrossrefApi
import cl.duocuc.cimuc.data.remote.CrossrefEnvelope
import cl.duocuc.cimuc.data.remote.ExternalPublication
import cl.duocuc.cimuc.data.repository.ExternalPublicationsRepository
import cl.duocuc.cimuc.viewmodel.ExternalPublicationsViewModel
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
class ExternalPublicationsViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun errorDeRedSeMuestraYFinalizaEstadoDeCarga() = runTest {
        val api = object : CrossrefApi {
            override suspend fun searchWorks(query: String, rows: Int, fields: String) = CrossrefEnvelope()
        }
        val repository = object : ExternalPublicationsRepository(api) {
            override suspend fun search(query: String): List<ExternalPublication> =
                throw IOException("sin conexión")
        }
        val viewModel = ExternalPublicationsViewModel(repository)

        viewModel.search()
        advanceUntilIdle()

        assertEquals("No se pudo conectar con Crossref. Revisa internet e intenta nuevamente.",
            viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
