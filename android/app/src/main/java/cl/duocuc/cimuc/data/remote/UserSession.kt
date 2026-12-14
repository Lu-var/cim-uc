package cl.duocuc.cimuc.data.remote

import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserSession(val profile: UserDto, password: String) {
    private val password = password

    val authorization: String
        get() {
            val credentials = "${profile.email}:$password".toByteArray(Charsets.UTF_8)
            return "Basic ${Base64.encodeToString(credentials, Base64.NO_WRAP)}"
        }

    fun withProfile(updated: UserDto) = UserSession(updated, password)
    fun withPassword(updated: String) = UserSession(profile, updated)
}

class UserSessionStore {
    private val mutableSession = MutableStateFlow<UserSession?>(null)
    val session: StateFlow<UserSession?> = mutableSession.asStateFlow()

    fun current(): UserSession? = mutableSession.value
    fun set(session: UserSession) { mutableSession.value = session }
    fun clear() { mutableSession.value = null }
}
