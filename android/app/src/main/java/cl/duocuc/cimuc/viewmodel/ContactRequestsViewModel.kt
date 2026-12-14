package cl.duocuc.cimuc.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.cimuc.data.remote.ContactRequestDto
import cl.duocuc.cimuc.data.remote.SaveContactRequestDto
import cl.duocuc.cimuc.data.repository.ContactoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class ContactRequestsUiState(
    val requests: List<ContactRequestDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val notice: String? = null
)

class ContactRequestsViewModel(private val repository: ContactoRepository) : ViewModel() {
    private val mutableUiState = MutableStateFlow(ContactRequestsUiState())
    val uiState: StateFlow<ContactRequestsUiState> = mutableUiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            mutableUiState.value = mutableUiState.value.copy(isLoading = true, error = null, notice = null)
            runCatchingCancellable { repository.getRemoteSolicitudes() }
                .onSuccess { rows -> mutableUiState.value = ContactRequestsUiState(requests = rows) }
                .onFailure { error ->
                    mutableUiState.value = ContactRequestsUiState(error = messageFor(error))
                }
        }
    }

    fun update(id: Long, request: SaveContactRequestDto) {
        viewModelScope.launch {
            mutableUiState.value = mutableUiState.value.copy(isLoading = true, error = null, notice = null)
            runCatchingCancellable { repository.actualizarSolicitudRemota(id, request) }
                .onSuccess { updated ->
                    mutableUiState.value = mutableUiState.value.copy(
                        requests = mutableUiState.value.requests.map { if (it.id == id) updated else it },
                        isLoading = false,
                        notice = "Solicitud actualizada."
                    )
                }
                .onFailure { error ->
                    mutableUiState.value = mutableUiState.value.copy(isLoading = false, error = messageFor(error))
                }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            mutableUiState.value = mutableUiState.value.copy(isLoading = true, error = null, notice = null)
            runCatchingCancellable { repository.eliminarSolicitudRemota(id) }
                .onSuccess {
                    mutableUiState.value = mutableUiState.value.copy(
                        requests = mutableUiState.value.requests.filterNot { it.id == id },
                        isLoading = false,
                        notice = "Solicitud eliminada."
                    )
                }
                .onFailure { error ->
                    mutableUiState.value = mutableUiState.value.copy(isLoading = false, error = messageFor(error))
                }
        }
    }

    private fun messageFor(error: Throwable): String = when (error) {
        is IOException -> "No se pudo conectar al backend. Revisa que esté disponible."
        is HttpException -> when (error.code()) {
            401 -> "La sesión expiró. Vuelve a iniciar sesión."
            404 -> "No se encontró la solicitud. Actualiza la lista."
            else -> "El backend respondió con un error (${error.code()})."
        }
        else -> error.message ?: "No se pudo completar la operación."
    }
}
