package cl.duocuc.cimuc.ui.screens.publicaciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duocuc.cimuc.data.remote.ExternalPublication
import cl.duocuc.cimuc.ui.components.TopAppBarCommon
import cl.duocuc.cimuc.viewmodel.ExternalPublicationsUiState

@Composable
fun ExternalPublicationsScreen(
    uiState: ExternalPublicationsUiState,
    onBack: () -> Unit,
    onQueryChanged: (String) -> Unit,
    onSearch: () -> Unit,
    onOpenPublication: (String) -> Unit
) {
    Scaffold(topBar = { TopAppBarCommon(title = "Investigación externa", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Publicaciones científicas relacionadas con construcción en madera. Datos consultados a Crossref; no se guardan en Room ni en el backend CIM UC.",
                style = MaterialTheme.typography.bodyMedium
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = uiState.query,
                    onValueChange = onQueryChanged,
                    label = { Text("Tema") },
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = onSearch, enabled = !uiState.isLoading, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Buscar")
                }
            }

            uiState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            if (uiState.hasSearched && !uiState.isLoading && uiState.publications.isEmpty() && uiState.error == null) {
                Text("Crossref no devolvió resultados para esta búsqueda.")
            }
            uiState.publications.forEach { publication ->
                PublicationCard(publication, onOpenPublication)
            }
        }
    }
}

@Composable
private fun PublicationCard(publication: ExternalPublication, onOpenPublication: (String) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(publication.title, style = MaterialTheme.typography.titleMedium)
            if (publication.authors.isNotBlank()) Text(publication.authors, style = MaterialTheme.typography.bodySmall)
            publication.year?.let { Text("Año: $it", style = MaterialTheme.typography.bodySmall) }
            publication.doi?.let { Text("DOI: $it", style = MaterialTheme.typography.bodySmall) }
            publication.url?.let { url ->
                Button(onClick = { onOpenPublication(url) }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Ver registro externo")
                }
            }
        }
    }
}
