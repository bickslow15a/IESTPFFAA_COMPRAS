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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.iestpffaacompras.data.entity.Sede
import com.example.iestpffaacompras.ui.ComprasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SedesScreen(
    viewModel: ComprasViewModel,
    onBack: () -> Unit,
) {
    val sedes by viewModel.sedes.collectAsStateWithLifecycle()
    var dialogOpen by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<Sede?>(null) }
    var confirmarBorrar by remember { mutableStateOf<Sede?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sedes") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editando = null
                dialogOpen = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar sede")
            }
        },
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { Text("Todas las sedes disponibles para asignar alumnos.", Modifier.padding(vertical = 8.dp)) }
            items(sedes, key = { it.id }) { sede ->
                Card(
                    onClick = {
                        editando = sede
                        dialogOpen = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(sede.nombre, style = MaterialTheme.typography.titleMedium)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 8.dp),
                        ) {
                            TextButton(onClick = {
                                editando = sede
                                dialogOpen = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                                Text("Editar")
                            }
                            TextButton(onClick = { confirmarBorrar = sede }) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }

    if (dialogOpen) {
        var texto by remember(editando) { mutableStateOf(editando?.nombre ?: "") }
        AlertDialog(
            onDismissRequest = { dialogOpen = false },
            title = { Text(if (editando == null) "Nueva sede" else "Editar sede") },
            text = {
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    label = { Text("Nombre del sitio / sede") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editando == null) {
                            viewModel.insertSede(texto) { err ->
                                if (err == null) dialogOpen = false
                            }
                        } else {
                            viewModel.updateSede(editando!!.copy(nombre = texto.trim())) { err ->
                                if (err == null) dialogOpen = false
                            }
                        }
                    },
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { dialogOpen = false }) { Text("Cancelar") }
            },
        )
    }

    confirmarBorrar?.let { s ->
        AlertDialog(
            onDismissRequest = { confirmarBorrar = null },
            title = { Text("Eliminar sede") },
            text = { Text("Se eliminarán también los datos vinculados si la base lo permite. ¿Continuar?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSede(s) { err ->
                            if (err == null) confirmarBorrar = null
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
