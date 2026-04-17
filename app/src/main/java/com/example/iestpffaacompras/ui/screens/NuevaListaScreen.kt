package com.example.iestpffaacompras.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.iestpffaacompras.ui.ComprasViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NuevaListaScreen(
    viewModel: ComprasViewModel,
    onBack: () -> Unit,
    onListaCreada: (Long) -> Unit,
) {
    val sedes by viewModel.sedes.collectAsStateWithLifecycle()
    var sedeId by remember { mutableStateOf(0L) }
    var sedeExpanded by remember { mutableStateOf(false) }
    var ciclo by remember { mutableStateOf("") }
    var curso by remember { mutableStateOf("") }
    var profesor by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(sedes) {
        if (sedeId == 0L && sedes.isNotEmpty()) sedeId = sedes.first().id
    }

    val ciclos by viewModel.ciclosPorSedeFlow(sedeId).collectAsStateWithLifecycle(emptyList())
    val sedeNombre = sedes.find { it.id == sedeId }?.nombre ?: ""

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva lista de clase") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Se cargarán todos los alumnos de la sede y ciclo indicados. Luego podrá marcar asistencia y pago.",
                style = MaterialTheme.typography.bodyMedium,
            )
            ExposedDropdownMenuBox(
                expanded = sedeExpanded,
                onExpandedChange = { sedeExpanded = !sedeExpanded },
            ) {
                OutlinedTextField(
                    value = sedeNombre,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Sede") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sedeExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                )
                DropdownMenu(
                    expanded = sedeExpanded,
                    onDismissRequest = { sedeExpanded = false },
                ) {
                    sedes.forEach { s ->
                        DropdownMenuItem(
                            text = { Text(s.nombre) },
                            onClick = {
                                sedeId = s.id
                                sedeExpanded = false
                            },
                        )
                    }
                }
            }
            OutlinedTextField(
                value = ciclo,
                onValueChange = { ciclo = it },
                label = { Text("Ciclo (debe coincidir con el registrado en alumnos)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (ciclos.isNotEmpty()) {
                Text("Ciclos existentes en esta sede:", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ciclos.forEach { c ->
                        FilterChip(
                            selected = ciclo == c,
                            onClick = { ciclo = c },
                            label = { Text(c) },
                        )
                    }
                }
            }
            OutlinedTextField(
                value = curso,
                onValueChange = { curso = it },
                label = { Text("Nombre del curso") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = profesor,
                onValueChange = { profesor = it },
                label = { Text("Nombre del profesor") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(
                onClick = {
                    viewModel.crearSesion(sedeId, ciclo, curso, profesor) { res ->
                        res.fold(
                            onSuccess = { id -> onListaCreada(id) },
                            onFailure = { e ->
                                error = e.message ?: "No se pudo crear la lista."
                            },
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Crear lista y abrir asistencia") }
        }
    }

    error?.let { msg ->
        AlertDialog(
            onDismissRequest = { error = null },
            title = { Text("Aviso") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { error = null }) { Text("Aceptar") }
            },
        )
    }
}
