package cl.duocuc.cimuc.ui.screens.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import cl.duocuc.cimuc.data.remote.UserSession
import cl.duocuc.cimuc.ui.components.TopAppBarCommon
import cl.duocuc.cimuc.viewmodel.AccountUiState

@Composable
fun ProfileScreen(
    session: UserSession,
    uiState: AccountUiState,
    onBack: () -> Unit,
    onSaveProfile: (String, String) -> Unit,
    onCurrentPasswordChanged: (String) -> Unit,
    onNewPasswordChanged: (String) -> Unit,
    onUpdatePassword: () -> Unit,
    onMyRequests: () -> Unit,
    onLogout: () -> Unit
) {
    var name by remember(session.profile.id) { mutableStateOf(session.profile.name) }
    var email by remember(session.profile.id) { mutableStateOf(session.profile.email) }
    LaunchedEffect(session.profile.id, session.profile.name, session.profile.email) {
        name = session.profile.name
        email = session.profile.email
    }

    Scaffold(topBar = { TopAppBarCommon(title = "Mi perfil", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Cuenta de usuario", style = MaterialTheme.typography.titleLarge)
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.padding(vertical = 4.dp))
            }
            OutlinedTextField(name, { name = it }, label = { Text("Nombre") }, singleLine = true,
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(email, { email = it }, label = { Text("Correo") }, singleLine = true,
                modifier = Modifier.fillMaxWidth())
            Button(onClick = { onSaveProfile(name, email) }, enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Guardar perfil")
            }

            Text("Cambiar contraseña", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = uiState.currentPassword,
                onValueChange = onCurrentPasswordChanged,
                label = { Text("Contraseña actual") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.newPassword,
                onValueChange = onNewPasswordChanged,
                label = { Text("Nueva contraseña (8 caracteres mínimo)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = onUpdatePassword, enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Actualizar contraseña")
            }

            uiState.notice?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            uiState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            OutlinedButton(onClick = onMyRequests, enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Mis solicitudes de contacto")
            }
            OutlinedButton(onClick = onLogout, enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Cerrar sesión")
            }
        }
    }
}
