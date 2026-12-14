package cl.duocuc.cimuc.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.cimuc.data.remote.ExternalPublication
import cl.duocuc.cimuc.data.repository.ExternalPublicationsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import retrofit2.HttpException

data class ExternalPublicationsUiState(
    val query: String = "mass timber construction wood",
    val publications: List<ExternalPublication> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val hasSearched: Boolean = false
)

class ExternalPublicationsViewModel(
    private val repository: ExternalPublicationsRepository
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(ExternalPublicationsUiState())
    val uiState: StateFlow<ExternalPublicationsUiState> = mutableUiState.asStateFlow()

    fun onQueryChanged(query: String) {
        mutableUiState.value = mutableUiState.value.copy(query = query, error = null)
    }

    fun search() {
        val query = mutableUiState.value.query.trim()
        if (query.isBlank()) {
            mutableUiState.value = mutableUiState.value.copy(error = "Escribe un tema de búsqueda.")
            return
        }
        viewModelScope.launch {
            mutableUiState.value = mutableUiState.value.copy(isLoading = true, error = null, hasSearched = true)
            runCatchingCancellable { repository.search(query) }
                .onSuccess { results ->
                    mutableUiState.value = mutableUiState.value.copy(
                        publications = results,
                        isLoading = false,
                        error = null
                    )
                }
                .onFailure { error ->
                    mutableUiState.value = mutableUiState.value.copy(
                        isLoading = false,
                        error = when (error) {
                            is IOException -> "No se pudo conectar con Crossref. Revisa internet e intenta nuevamente."
                            is HttpException -> "Crossref respondió con error HTTP ${error.code()}. Intenta más tarde."
                            else -> "No fue posible consultar las publicaciones externas."
                        }
                    )
                }
        }
    }
}
