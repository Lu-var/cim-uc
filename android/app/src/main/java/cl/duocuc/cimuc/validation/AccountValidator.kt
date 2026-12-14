package cl.duocuc.cimuc.validation

/** Valida datos de cuenta antes de enviar solicitudes al backend. */
object AccountValidator {
    private val emailPattern = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")

    fun validateLogin(email: String, password: String): String? = when {
        email.isBlank() || password.isBlank() -> "Ingresa correo y contraseña."
        !emailPattern.matches(email.trim()) -> "Ingresa un correo válido."
        else -> null
    }

    fun validateRegistration(name: String, email: String, password: String): String? = when {
        name.isBlank() -> "Ingresa tu nombre."
        name.trim().length > 100 -> "El nombre no puede superar 100 caracteres."
        !emailPattern.matches(email.trim()) -> "Ingresa un correo válido."
        password.length !in 8..72 -> "La contraseña debe tener entre 8 y 72 caracteres."
        else -> null
    }

    fun validateRecoveryEmail(email: String): String? = when {
        email.isBlank() -> "Ingresa el correo de la cuenta."
        !emailPattern.matches(email.trim()) -> "Ingresa un correo válido."
        else -> null
    }

    fun validateProfile(name: String, email: String): String? = when {
        name.isBlank() -> "Ingresa tu nombre."
        name.trim().length > 100 -> "El nombre no puede superar 100 caracteres."
        !emailPattern.matches(email.trim()) -> "Ingresa un correo válido."
        else -> null
    }
}
