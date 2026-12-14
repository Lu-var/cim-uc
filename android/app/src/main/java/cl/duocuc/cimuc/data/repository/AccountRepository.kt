package cl.duocuc.cimuc.data.repository

import cl.duocuc.cimuc.data.remote.CimApi
import cl.duocuc.cimuc.data.remote.RegisterRequestDto
import cl.duocuc.cimuc.data.remote.PasswordRecoveryConfirmDto
import cl.duocuc.cimuc.data.remote.PasswordRecoveryRequestDto
import cl.duocuc.cimuc.data.remote.PasswordRecoveryResponseDto
import cl.duocuc.cimuc.data.remote.UpdatePasswordRequestDto
import cl.duocuc.cimuc.data.remote.UpdateProfileRequestDto
import cl.duocuc.cimuc.data.remote.UserDto
import cl.duocuc.cimuc.data.remote.UserSession
import cl.duocuc.cimuc.data.remote.UserSessionStore
import android.util.Base64

class AccountRepository(
    private val api: CimApi,
    private val sessionStore: UserSessionStore
) {
    suspend fun login(email: String, password: String): UserSession {
        val normalizedEmail = email.trim().lowercase()
        val session = UserSession(
            profile = api.getProfile(basicHeader(normalizedEmail, password)),
            password = password
        )
        sessionStore.set(session)
        return session
    }

    suspend fun register(name: String, email: String, password: String): UserSession {
        val normalizedEmail = email.trim().lowercase()
        api.register(RegisterRequestDto(name.trim(), normalizedEmail, password))
        return login(normalizedEmail, password)
    }

    suspend fun requestPasswordRecovery(email: String): PasswordRecoveryResponseDto =
        api.requestPasswordRecovery(PasswordRecoveryRequestDto(email.trim().lowercase()))

    suspend fun confirmPasswordRecovery(email: String, code: String, newPassword: String) {
        api.confirmPasswordRecovery(
            PasswordRecoveryConfirmDto(email.trim().lowercase(), code.trim(), newPassword)
        )
    }

    suspend fun updateProfile(name: String, email: String): UserDto {
        val session = sessionStore.current() ?: error("Inicia sesión para continuar.")
        val updated = api.updateProfile(
            session.authorization,
            UpdateProfileRequestDto(name.trim(), email.trim().lowercase())
        )
        sessionStore.set(session.withProfile(updated))
        return updated
    }

    suspend fun updatePassword(currentPassword: String, newPassword: String) {
        val session = sessionStore.current() ?: error("Inicia sesión para continuar.")
        api.updatePassword(
            session.authorization,
            UpdatePasswordRequestDto(currentPassword, newPassword)
        )
        sessionStore.set(session.withPassword(newPassword))
    }

    private fun basicHeader(email: String, password: String): String {
        val credentials = "$email:$password".toByteArray(Charsets.UTF_8)
        return "Basic ${Base64.encodeToString(credentials, Base64.NO_WRAP)}"
    }
}
