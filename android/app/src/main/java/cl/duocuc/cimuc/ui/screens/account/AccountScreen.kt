package cl.duocuc.cimuc.ui.screens.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import cl.duocuc.cimuc.viewmodel.AccountUiState

@Composable
fun AccountScreen(
    uiState: AccountUiState,
    onNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onToggleMode: (Boolean) -> Unit,
    onRequestRecovery: () -> Unit,
    onConfirmRecovery: () -> Unit,
    onRecoveryCodeChanged: (String) -> Unit,
    onNewPasswordChanged: (String) -> Unit,
    onForgotPassword: () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("CIM UC", style = MaterialTheme.typography.headlineLarge)
            Text(
                when {
                    uiState.isRecoveryMode -> "Recuperación de contraseña de prueba"
                    uiState.isRegisterMode -> "Crea una cuenta de prueba"
                    else -> "Ingresa para explorar"
                },
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )

            if (uiState.isRegisterMode && !uiState.isRecoveryMode) {
                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = onNameChanged,
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = uiState.email,
                onValueChange = onEmailChanged,
                label = { Text("Correo de prueba") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            if (!uiState.isRecoveryMode) {
                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChanged,
                    label = { Text("Contraseña") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (uiState.recoveryRequested) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = uiState.recoveryCode,
                    onValueChange = onRecoveryCodeChanged,
                    label = { Text("Código de 6 dígitos") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = uiState.newPassword,
                    onValueChange = onNewPasswordChanged,
                    label = { Text("Nueva contraseña (8 caracteres mínimo)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(
                if (uiState.isRecoveryMode) {
                    "MVP académico: el código de prueba se muestra aquí; no se envía por correo."
                } else {
                    "Usa datos sintéticos. La sesión se conserva solo mientras la app está abierta."
                },
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )

            uiState.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 12.dp))
            }

            uiState.notice?.let {
                Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 12.dp))
            }

            if (uiState.isRecoveryMode) {
                Button(
                    onClick = if (uiState.recoveryRequested) onConfirmRecovery else onRequestRecovery,
                    enabled = !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(top = 16.dp)
                ) {
                    if (uiState.isLoading) CircularProgressIndicator()
                    else Text(if (uiState.recoveryRequested) "Restablecer contraseña" else "Solicitar código")
                }
                OutlinedButton(
                    onClick = { onToggleMode(false) },
                    enabled = !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("Volver a iniciar sesión") }
            } else {
                Button(
                    onClick = if (uiState.isRegisterMode) onRegister else onLogin,
                    enabled = !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(top = 16.dp)
                ) {
                    if (uiState.isLoading) CircularProgressIndicator()
                    else Text(if (uiState.isRegisterMode) "Crear cuenta" else "Iniciar sesión")
                }
                OutlinedButton(
                    onClick = { onToggleMode(!uiState.isRegisterMode) },
                    enabled = !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(if (uiState.isRegisterMode) "Ya tengo una cuenta" else "Crear cuenta de usuario")
                }
                if (!uiState.isRegisterMode) {
                    OutlinedButton(
                        onClick = onForgotPassword,
                        enabled = !uiState.isLoading,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text("Olvidé mi contraseña") }
                }
            }
        }
    }
}
