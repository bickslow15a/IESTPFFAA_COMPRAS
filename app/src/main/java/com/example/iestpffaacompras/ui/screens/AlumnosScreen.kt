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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import com.example.iestpffaacompras.data.entity.Alumno
import com.example.iestpffaacompras.ui.ComprasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlumnosScreen(
    viewModel: ComprasViewModel,
    onBack: () -> Unit,
) {
    val sedes by viewModel.sedes.collectAsStateWithLifecycle()
    val alumnos by viewModel.alumnos.collectAsStateWithLifecycle()
    val sedeMap = remember(sedes) { sedes.associateBy { it.id } }

    var sedeExpanded by remember { mutableStateOf(false) }
    var sedeIdSeleccionada by remember { mutableStateOf(0L) }

    LaunchedEffect(sedes) {
        if (sedeIdSeleccionada == 0L && sedes.isNotEmpty()) {
            sedeIdSeleccionada = sedes.first().id
        }
    }

    var nombre by remember { mutableStateOf("") }
    var ciclo by remember { mutableStateOf("") }
    var celular by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }

    var editando by remember { mutableStateOf<Alumno?>(null) }
    var confirmarBorrar by remember { mutableStateOf<Alumno?>(null) }

    val sedeLabel = sedeMap[sedeIdSeleccionada]?.nombre ?: "Seleccione sede"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alumnos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    "Registre alumnos por ciclo y sede. Celular y correo son opcionales pero recomendados.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                ExposedDropdownMenuBox(
                    expanded = sedeExpanded,
                    onExpandedChange = { sedeExpanded = !sedeExpanded },
                ) {
                    OutlinedTextField(
                        value = sedeLabel,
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
                                    sedeIdSeleccionada = s.id
                                    sedeExpanded = false
                                },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Apellidos y nombres") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                )
                OutlinedTextField(
                    value = ciclo,
                    onValueChange = { ciclo = it },
                    label = { Text("Ciclo (ej. I, II, 2024-I)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = celular,
                    onValueChange = { celular = it },
                    label = { Text("Celular") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo electrónico") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                TextButton(
                    onClick = {
                        viewModel.insertAlumno(nombre, ciclo, sedeIdSeleccionada, celular, correo) {
                            if (it == null) {
                                nombre = ""
                                ciclo = ""
                                celular = ""
                                correo = ""
                            }
                        }
                    },
                    modifier = Modifier.padding(top = 4.dp),
                ) { Text("Guardar alumno") }
            }

            items(alumnos, key = { it.id }) { a ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(a.nombreCompleto, style = MaterialTheme.typography.titleMedium)
                        Text("Ciclo: ${a.ciclo}", style = MaterialTheme.typography.bodyMedium)
                        Text("Sede: ${sedeMap[a.sedeId]?.nombre ?: "—"}", style = MaterialTheme.typography.bodySmall)
                        if (a.celular.isNotBlank()) Text("Cel.: ${a.celular}", style = MaterialTheme.typography.bodySmall)
                        if (a.correo.isNotBlank()) Text("Correo: ${a.correo}", style = MaterialTheme.typography.bodySmall)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 8.dp),
                        ) {
                            TextButton(onClick = { editando = a }) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                                Text("Editar")
                            }
                            TextButton(onClick = { confirmarBorrar = a }) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }

    editando?.let { a ->
        var n by remember(a.id) { mutableStateOf(a.nombreCompleto) }
        var c by remember(a.id) { mutableStateOf(a.ciclo) }
        var ce by remember(a.id) { mutableStateOf(a.celular) }
        var co by remember(a.id) { mutableStateOf(a.correo) }
        var sd by remember(a.id) { mutableStateOf(a.sedeId) }
        var exp by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { editando = null },
            title = { Text("Editar alumno") },
            text = {
                Column {
                    ExposedDropdownMenuBox(expanded = exp, onExpandedChange = { exp = !exp }) {
                        OutlinedTextField(
                            value = sedeMap[sd]?.nombre ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Sede") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = exp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                        )
                        DropdownMenu(expanded = exp, onDismissRequest = { exp = false }) {
                            sedes.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text(s.nombre) },
                                    onClick = {
                                        sd = s.id
                                        exp = false
                                    },
                                )
                            }
                        }
                    }
                    OutlinedTextField(n, { n = it }, label = { Text("Nombres") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(c, { c = it }, label = { Text("Ciclo") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(ce, { ce = it }, label = { Text("Celular") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(co, { co = it }, label = { Text("Correo") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.updateAlumno(
                            a.copy(
                                nombreCompleto = n.trim(),
                                ciclo = c.trim(),
                                sedeId = sd,
                                celular = ce.trim(),
                                correo = co.trim(),
                            ),
                        ) { if (it == null) editando = null }
                    },
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { editando = null }) { Text("Cancelar") }
            },
        )
    }

    confirmarBorrar?.let { a ->
        AlertDialog(
            onDismissRequest = { confirmarBorrar = null },
            title = { Text("Eliminar alumno") },
            text = { Text("¿Eliminar a ${a.nombreCompleto}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAlumno(a) {
                            if (it == null) confirmarBorrar = null
                        }
                    },
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrar = null }) { Text("Cancelar") }
            },
        )
    }
}
