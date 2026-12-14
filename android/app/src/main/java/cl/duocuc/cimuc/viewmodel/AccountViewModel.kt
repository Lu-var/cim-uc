package cl.duocuc.cimuc.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.cimuc.data.remote.UserSession
import cl.duocuc.cimuc.data.remote.UserSessionStore
import cl.duocuc.cimuc.data.repository.AccountRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class AccountUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val currentPassword: String = "",
    val newPassword: String = "",
    val isRegisterMode: Boolean = false,
    val isRecoveryMode: Boolean = false,
    val recoveryRequested: Boolean = false,
    val recoveryCode: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val notice: String? = null
)

class AccountViewModel(
    private val repository: AccountRepository,
    private val sessionStore: UserSessionStore
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = mutableUiState.asStateFlow()
    val session: StateFlow<UserSession?> = sessionStore.session

    fun onNameChanged(value: String) = update { copy(name = value, error = null, notice = null) }
    fun onEmailChanged(value: String) = update { copy(email = value, error = null, notice = null) }
    fun onPasswordChanged(value: String) = update { copy(password = value, error = null, notice = null) }
    fun onCurrentPasswordChanged(value: String) = update { copy(currentPassword = value, error = null, notice = null) }
    fun onNewPasswordChanged(value: String) = update { copy(newPassword = value, error = null, notice = null) }
    fun onRecoveryCodeChanged(value: String) = update { copy(recoveryCode = value.filter(Char::isDigit).take(6), error = null) }

    fun setRegisterMode(enabled: Boolean) {
        mutableUiState.value = mutableUiState.value.copy(
            isRegisterMode = enabled,
            isRecoveryMode = false,
            recoveryRequested = false,
            recoveryCode = "",
            newPassword = "",
            error = null,
            notice = null
        )
    }

    fun setRecoveryMode(enabled: Boolean) {
        mutableUiState.value = mutableUiState.value.copy(
            isRegisterMode = false,
            isRecoveryMode = enabled,
            recoveryRequested = false,
            recoveryCode = "",
            newPassword = "",
            error = null,
            notice = null
        )
    }

    fun login() {
        val state = mutableUiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            mutableUiState.value = state.copy(error = "Ingresa correo y contraseña.")
            return
        }
        viewModelScope.launch {
            mutableUiState.value = state.copy(isLoading = true, error = null, notice = null)
            runCatching { repository.login(state.email, state.password) }
                .onSuccess { mutableUiState.value = AccountUiState() }
                .onFailure { error ->
                    mutableUiState.value = state.copy(isLoading = false, error = messageFor(error))
                }
        }
    }

    fun register() {
        val state = mutableUiState.value
        when {
            state.name.isBlank() || state.email.isBlank() || state.password.length < 8 -> {
                mutableUiState.value = state.copy(error = "Completa los campos; la contraseña requiere 8 caracteres.")
                return
            }
        }
        viewModelScope.launch {
            mutableUiState.value = state.copy(isLoading = true, error = null, notice = null)
            runCatching { repository.register(state.name, state.email, state.password) }
                .onSuccess { mutableUiState.value = AccountUiState() }
                .onFailure { error ->
                    mutableUiState.value = state.copy(isLoading = false, error = messageFor(error))
                }
        }
    }

    fun requestRecovery() {
        val state = mutableUiState.value
        if (state.email.isBlank()) {
            mutableUiState.value = state.copy(error = "Ingresa el correo de la cuenta.")
            return
        }
        viewModelScope.launch {
            mutableUiState.value = state.copy(isLoading = true, error = null, notice = null)
            runCatching { repository.requestPasswordRecovery(state.email) }
                .onSuccess { response ->
                    mutableUiState.value = state.copy(
                        isLoading = false,
                        isRecoveryMode = true,
                        recoveryRequested = true,
                        notice = response.demoCode?.let { "Código de prueba: $it" } ?: response.message
                    )
                }
                .onFailure { error ->
                    mutableUiState.value = state.copy(isLoading = false, error = messageFor(error))
                }
        }
    }

    fun confirmRecovery() {
        val state = mutableUiState.value
        if (state.recoveryCode.length != 6 || state.newPassword.length < 8) {
            mutableUiState.value = state.copy(error = "Ingresa el código de 6 dígitos y una contraseña de 8 caracteres.")
            return
        }
        viewModelScope.launch {
            mutableUiState.value = state.copy(isLoading = true, error = null, notice = null)
            runCatching {
                repository.confirmPasswordRecovery(state.email, state.recoveryCode, state.newPassword)
            }.onSuccess {
                mutableUiState.value = AccountUiState(
                    email = state.email,
                    notice = "Contraseña restablecida. Inicia sesión con la nueva contraseña."
                )
            }.onFailure { error ->
                mutableUiState.value = state.copy(isLoading = false, error = messageFor(error))
            }
        }
    }

    fun updateProfile(name: String, email: String) {
        viewModelScope.launch {
            mutableUiState.value = mutableUiState.value.copy(isLoading = true, error = null, notice = null)
            runCatching { repository.updateProfile(name, email) }
                .onSuccess { mutableUiState.value = AccountUiState(notice = "Perfil actualizado.") }
                .onFailure { error ->
                    mutableUiState.value = mutableUiState.value.copy(isLoading = false, error = messageFor(error))
                }
        }
    }

    fun updatePassword() {
        val state = mutableUiState.value
        if (state.currentPassword.isBlank() || state.newPassword.length < 8) {
            mutableUiState.value = state.copy(error = "Ingresa la contraseña actual y una nueva de 8 caracteres.")
            return
        }
        viewModelScope.launch {
            mutableUiState.value = state.copy(isLoading = true, error = null, notice = null)
            runCatching { repository.updatePassword(state.currentPassword, state.newPassword) }
                .onSuccess {
                    mutableUiState.value = AccountUiState(notice = "Contraseña actualizada.")
                }
                .onFailure { error ->
                    mutableUiState.value = state.copy(isLoading = false, error = messageFor(error))
                }
        }
    }

    fun logout() = sessionStore.clear()

    private inline fun update(transform: AccountUiState.() -> AccountUiState) {
        mutableUiState.value = mutableUiState.value.transform()
    }

    private fun messageFor(error: Throwable): String = when (error) {
        is IOException -> "No se pudo conectar al servicio. Revisa que el backend esté disponible."
        is HttpException -> when (error.code()) {
            401 -> "Correo o contraseña incorrectos."
            409 -> "Ese correo ya tiene una cuenta."
            400 -> "Revisa los datos ingresados."
            else -> "El servicio respondió con un error (${error.code()})."
        }
        else -> error.message ?: "No se pudo completar la operación."
    }
}
