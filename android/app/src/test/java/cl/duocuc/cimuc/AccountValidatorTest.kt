package cl.duocuc.cimuc

import cl.duocuc.cimuc.validation.AccountValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccountValidatorTest {
    @Test
    fun registroValidoEsAceptado() {
        assertNull(AccountValidator.validateRegistration("Usuario Demo", "demo@example.test", "ClaveDemo123"))
    }

    @Test
    fun registroInvalidoExplicaElCampoQueDebeCorregirse() {
        assertEquals("Ingresa un correo válido.",
            AccountValidator.validateRegistration("Usuario Demo", "correo-invalido", "ClaveDemo123"))
        assertEquals("La contraseña debe tener entre 8 y 72 caracteres.",
            AccountValidator.validateRegistration("Usuario Demo", "demo@example.test", "corta"))
    }

    @Test
    fun edicionDePerfilRechazaNombreVacio() {
        assertEquals("Ingresa tu nombre.", AccountValidator.validateProfile("  ", "demo@example.test"))
    }
}
