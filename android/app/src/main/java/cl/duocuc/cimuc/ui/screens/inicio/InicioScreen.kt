
package cl.duocuc.cimuc.ui.screens.inicio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cl.duocuc.cimuc.domain.model.Conteos
import cl.duocuc.cimuc.domain.model.TipoContenido
import cl.duocuc.cimuc.ui.components.TopAppBarCommon

// Actividades se mantiene fuera de Explorar
private data class AccesoTipo(
    val tipo: TipoContenido?,
    val conteo: Int,
    val icono: ImageVector
) {
    val etiqueta: String get() = tipo?.etiquetaPlural ?: "Actividades"
}

// P-01 Inicio
@Composable
fun InicioScreen(
    conteos: Conteos,
    catalogLoading: Boolean = false,
    catalogOffline: Boolean = false,
    onBuscar: () -> Unit,
    onTipoSeleccionado: (TipoContenido) -> Unit,
    onActividades: () -> Unit,
    onPerfil: () -> Unit,
    onPublicacionesExternas: () -> Unit,
    isDarkTheme: Boolean = false,
    onToggleTheme: (() -> Unit)? = null
) {
    val accesos = listOf(
        AccesoTipo(TipoContenido.PROYECTO, conteos.proyectos, Icons.Filled.Hub),
        AccesoTipo(TipoContenido.CAPACIDAD, conteos.capacidades, Icons.Filled.WorkspacePremium),
        AccesoTipo(TipoContenido.INTEGRANTE, conteos.integrantes, Icons.Filled.Groups),
        AccesoTipo(TipoContenido.PUBLICACION, conteos.publicaciones, Icons.Filled.Search),
        AccesoTipo(null, conteos.actividades, Icons.Filled.Event)
    )

    // Se mantiene una única instancia durante las recomposiciones
    val interactionSource = remember {
        MutableInteractionSource()
    }

    // Detecta cuando se suelta el campo de búsqueda
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                onBuscar()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBarCommon(
                title = "CIM UC",
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Bienvenido al Centro UC de Innovación en Madera. Explora proyectos, " +
                        "capacidades I+D, integrantes, publicaciones y actividades del centro.",
                style = MaterialTheme.typography.bodyLarge
            )

            if (catalogLoading) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(modifier = Modifier.height(20.dp))
                    Text("Actualizando catálogo…", style = MaterialTheme.typography.bodySmall)
                }
            } else if (catalogOffline) {
                Text(
                    "Backend no disponible. Se mantienen los datos locales de demostración.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedTextField(
                value = "",
                onValueChange = {},
                readOnly = true,
                placeholder = {
                    Text("Buscar proyectos, capacidades…")
                },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .semantics {
                        contentDescription = "Campo de búsqueda"
                    },
                enabled = true,
                interactionSource = interactionSource,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            accesos.forEach { acceso ->
                Card(
                    onClick = {
                        val tipo = acceso.tipo
                        if (tipo == null) {
                            onActividades()
                        } else {
                            onTipoSeleccionado(tipo)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = acceso.icono,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = acceso.etiqueta,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = acceso.conteo.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Card(
                onClick = onPublicacionesExternas,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(Icons.Filled.Science, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Publicaciones científicas externas", style = MaterialTheme.typography.titleMedium)
                }
            }

            Card(
                onClick = onPerfil,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Mi perfil", style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
