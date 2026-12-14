package cl.duocuc.cimuc

import cl.duocuc.cimuc.data.remote.UserDto
import cl.duocuc.cimuc.data.remote.UserSession
import org.junit.Assert.assertFalse
import org.junit.Test

class UserSessionTest {
    @Test
    fun textoDeSesionNoExponeLaContrasena() {
        val session = UserSession(
            UserDto(id = 7L, name = "Usuario Demo", email = "demo@example.test"),
            "ClaveDemo123"
        )

        assertFalse(session.toString().contains("ClaveDemo123"))
    }
}
