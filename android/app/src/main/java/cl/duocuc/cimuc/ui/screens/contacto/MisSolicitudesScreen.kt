package cl.duocuc.cimuc.ui.screens.contacto

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duocuc.cimuc.data.remote.ContactRequestDto
import cl.duocuc.cimuc.data.remote.SaveContactRequestDto
import cl.duocuc.cimuc.ui.components.TopAppBarCommon
import cl.duocuc.cimuc.viewmodel.ContactRequestsUiState

@Composable
fun MisSolicitudesScreen(
    uiState: ContactRequestsUiState,
    onBack: () -> Unit,
    onReload: () -> Unit,
    onUpdate: (Long, SaveContactRequestDto) -> Unit,
    onDelete: (Long) -> Unit
) {
    var editing by remember { mutableStateOf<ContactRequestDto?>(null) }
    var deleting by remember { mutableStateOf<ContactRequestDto?>(null) }
    LaunchedEffect(uiState.notice) {
        if (uiState.notice == "Solicitud actualizada.") editing = null
    }

    Scaffold(topBar = { TopAppBarCommon(title = "Mis solicitudes", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Estas solicitudes pertenecen a tu cuenta de usuario y se guardan en el backend de demostración.")
            OutlinedButton(onClick = onReload, enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Actualizar lista") }
            uiState.notice?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            uiState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (uiState.isLoading) CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            if (!uiState.isLoading && uiState.error == null && uiState.requests.isEmpty()) {
                Text("No tienes solicitudes de contacto todavía.")
            }
            uiState.requests.forEach { request ->
                RequestCard(request, onEdit = { editing = request }, onDelete = { deleting = request })
            }
        }
    }

    editing?.let { request ->
        EditRequestDialog(
            request = request,
            onDismiss = { editing = null },
            onSave = { updated -> onUpdate(request.id, updated) }
        )
    }
    deleting?.let { request ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Eliminar solicitud") },
            text = { Text("¿Eliminar la solicitud sobre ${request.projectTitle}?") },
            confirmButton = {
                TextButton(onClick = { onDelete(request.id); deleting = null }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun RequestCard(request: ContactRequestDto, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(request.projectTitle, style = MaterialTheme.typography.titleMedium)
            Text("${request.contactName} · ${request.contactEmail}")
            if (!request.reason.isNullOrBlank()) Text("Motivo: ${request.reason}")
            Text(request.message)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onEdit, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Editar") }
                OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text("Eliminar")
                }
            }
        }
    }
}

@Composable
private fun EditRequestDialog(
    request: ContactRequestDto,
    onDismiss: () -> Unit,
    onSave: (SaveContactRequestDto) -> Unit
) {
    var name by remember(request.id) { mutableStateOf(request.contactName) }
    var email by remember(request.id) { mutableStateOf(request.contactEmail) }
    var organization by remember(request.id) { mutableStateOf(request.organization.orEmpty()) }
    var reason by remember(request.id) { mutableStateOf(request.reason.orEmpty()) }
    var message by remember(request.id) { mutableStateOf(request.message) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar solicitud") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nombre") }, singleLine = true)
                OutlinedTextField(email, { email = it }, label = { Text("Correo") }, singleLine = true)
                OutlinedTextField(organization, { organization = it }, label = { Text("Organización") }, singleLine = true)
                OutlinedTextField(reason, { reason = it }, label = { Text("Motivo") }, singleLine = true)
                OutlinedTextField(message, { message = it }, label = { Text("Mensaje") }, minLines = 3)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        SaveContactRequestDto(
                            projectId = request.projectId,
                            contactName = name.trim(),
                            contactEmail = email.trim(),
                            organization = organization.trim(),
                            reason = reason.trim(),
                            message = message.trim()
                        )
                    )
                },
                enabled = name.isNotBlank() && email.isNotBlank() && message.isNotBlank()
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
