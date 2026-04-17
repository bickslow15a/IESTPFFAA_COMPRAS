package com.example.iestpffaacompras.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.iestpffaacompras.data.dao.RegistroConDetalle
import com.example.iestpffaacompras.ui.ComprasViewModel
import com.example.iestpffaacompras.util.ReportExporter
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val fechaFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsistenciaScreen(
    sesionId: Long,
    viewModel: ComprasViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sedes by viewModel.sedes.collectAsStateWithLifecycle()
    val registros by viewModel.observeRegistros(sesionId).collectAsStateWithLifecycle(emptyList())

    var tituloSesion by remember { mutableStateOf("") }
    var meta by remember { mutableStateOf("") }
    var sedeNombre by remember { mutableStateOf("") }
    var confirmarEliminar by remember { mutableStateOf(false) }
    var errorExport by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(sesionId, sedes) {
        val s = viewModel.getSesion(sesionId) ?: return@LaunchedEffect
        tituloSesion = s.nombreCurso
        meta = "${s.nombreProfesor} · Ciclo ${s.ciclo} · ${fechaFmt.format(Date(s.fechaCreacion))}"
        sedeNombre = sedes.find { it.id == s.sedeId }?.nombre ?: ""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tituloSesion.ifBlank { "Lista" }) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                try {
                                    val s = viewModel.getSesion(sesionId) ?: return@launch
                                    val filas = viewModel.getRegistrosExport(sesionId)
                                    val dir = File(context.cacheDir, "exports")
                                    val archivo = ReportExporter.escribirCsvExcelCompatible(
                                        directorio = dir,
                                        tituloBase = s.nombreCurso,
                                        cabeceraExtra = listOf(
                                            "Institución" to "IESTPFFAA COMPRAS",
                                            "Sede" to sedeNombre,
                                            "Ciclo" to s.ciclo,
                                            "Curso" to s.nombreCurso,
                                            "Profesor" to s.nombreProfesor,
                                            "Fecha lista" to fechaFmt.format(Date(s.fechaCreacion)),
                                        ),
                                        filas = filas,
                                    )
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        archivo,
                                    )
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/csv"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        putExtra(Intent.EXTRA_SUBJECT, "Reporte ${s.nombreCurso}")
                                    }
                                    context.startActivity(Intent.createChooser(send, "Exportar (abrir en Excel)"))
                                } catch (e: Exception) {
                                    errorExport = e.message
                                }
                            }
                        },
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Exportar Excel")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "Marque asistencia y si pagó la compra de componentes del curso.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 12.dp),
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(registros, key = { it.registroId }) { r ->
                    RegistroCard(r, viewModel)
                }
            }
            TextButton(
                onClick = { confirmarEliminar = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
            ) { Text("Eliminar esta lista") }
        }
    }

    if (confirmarEliminar) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            title = { Text("Eliminar lista") },
            text = { Text("Se borrará esta lista y sus marcas de asistencia y pago.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            val s = viewModel.getSesion(sesionId)
                            if (s != null) {
                                viewModel.deleteSesion(s) {
                                    confirmarEliminar = false
                                    onBack()
                                }
                            }
                        }
                    },
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminar = false }) { Text("Cancelar") }
            },
        )
    }

    errorExport?.let { msg ->
        AlertDialog(
            onDismissRequest = { errorExport = null },
            title = { Text("Error") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { errorExport = null }) { Text("Aceptar") }
            },
        )
    }
}

@Composable
private fun RegistroCard(r: RegistroConDetalle, viewModel: ComprasViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(r.nombreCompleto, style = MaterialTheme.typography.titleSmall)
            Text(
                "${r.ciclo} · ${r.celular} · ${r.correo}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Asistió")
                Switch(
                    checked = r.asistio,
                    onCheckedChange = { viewModel.setAsistencia(r.registroId, it) },
                )
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Pagó componentes")
                Switch(
                    checked = r.pagoComponentes,
                    onCheckedChange = { viewModel.setPago(r.registroId, it) },
                )
            }
        }
    }
}
