package com.example.iestpffaacompras.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.iestpffaacompras.data.entity.Alumno
import com.example.iestpffaacompras.ui.ComprasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MigrarScreen(
    viewModel: ComprasViewModel,
    onBack: () -> Unit,
) {
    val sedes by viewModel.sedes.collectAsStateWithLifecycle()
    val alumnos by viewModel.alumnos.collectAsStateWithLifecycle()
    val sedeMap = remember(sedes) { sedes.associateBy { it.id } }

    var filtroSedeId by remember { mutableStateOf<Long?>(null) }
    var filtroExpanded by remember { mutableStateOf(false) }
    val filtroLabel = when (filtroSedeId) {
        null -> "Todas las sedes"
        else -> sedeMap[filtroSedeId]?.nombre ?: "—"
    }

    val listaFiltrada = remember(alumnos, filtroSedeId) {
        if (filtroSedeId == null) alumnos else alumnos.filter { it.sedeId == filtroSedeId }
    }

    var seleccion by remember { mutableStateOf(setOf<Long>()) }
    LaunchedEffect(listaFiltrada) {
        seleccion = seleccion.filter { id -> listaFiltrada.any { it.id == id } }.toSet()
    }

    var destinoExpanded by remember { mutableStateOf(false) }
    var destinoSedeId by remember { mutableStateOf(0L) }
    var dialogMigrar by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Migrar de sede") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { dialogMigrar = true },
                text = { Text("Migrar selección") },
                icon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
        ) {
            Text(
                "Seleccione alumnos y elija la sede de destino.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            ExposedDropdownMenuBox(
                expanded = filtroExpanded,
                onExpandedChange = { filtroExpanded = !filtroExpanded },
            ) {
                OutlinedTextField(
                    value = filtroLabel,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Filtrar por sede") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = filtroExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                )
                DropdownMenu(
                    expanded = filtroExpanded,
                    onDismissRequest = { filtroExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("Todas las sedes") },
                        onClick = {
                            filtroSedeId = null
                            filtroExpanded = false
                        },
                    )
                    sedes.forEach { s ->
                        DropdownMenuItem(
                            text = { Text(s.nombre) },
                            onClick = {
                                filtroSedeId = s.id
                                filtroExpanded = false
                            },
                        )
                    }
                }
            }
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 16.dp),
            ) {
                items(listaFiltrada, key = { it.id }) { alumno ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = seleccion.contains(alumno.id),
                                onCheckedChange = { checked ->
                                    seleccion = if (checked) {
                                        seleccion + alumno.id
                                    } else {
                                        seleccion - alumno.id
                                    }
                                },
                            )
                            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                                Text(alumno.nombreCompleto, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Sede: ${sedeMap[alumno.sedeId]?.nombre ?: "—"} · Ciclo: ${alumno.ciclo}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (dialogMigrar) {
        AlertDialog(
            onDismissRequest = { dialogMigrar = false },
            title = { Text("Sede de destino") },
            text = {
                ExposedDropdownMenuBox(
                    expanded = destinoExpanded,
                    onExpandedChange = { destinoExpanded = !destinoExpanded },
                ) {
                    OutlinedTextField(
                        value = sedeMap[destinoSedeId]?.nombre ?: "Seleccione",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Nueva sede") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = destinoExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                    )
                    DropdownMenu(
                        expanded = destinoExpanded,
                        onDismissRequest = { destinoExpanded = false },
                    ) {
                        sedes.forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s.nombre) },
                                onClick = {
                                    destinoSedeId = s.id
                                    destinoExpanded = false
                                },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.migrarAlumnos(seleccion.toList(), destinoSedeId) {
                            if (it == null) {
                                dialogMigrar = false
                                seleccion = emptySet()
                            }
                        }
                    },
                ) { Text("Migrar") }
            },
            dismissButton = {
                TextButton(onClick = { dialogMigrar = false }) { Text("Cancelar") }
            },
        )
    }
}
