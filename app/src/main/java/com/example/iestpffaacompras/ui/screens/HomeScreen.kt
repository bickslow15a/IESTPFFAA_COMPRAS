package com.example.iestpffaacompras.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.iestpffaacompras.ui.components.MenuCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenSedes: () -> Unit,
    onOpenAlumnos: () -> Unit,
    onOpenMigrar: () -> Unit,
    onOpenNuevaLista: () -> Unit,
    onOpenSesiones: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("IESTPFFAA COMPRAS") },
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
                "Gestión de alumnos por ciclo y sede, asistencia y pago de componentes.",
                modifier = Modifier.padding(bottom = 8.dp),
            )
            MenuCard(
                title = "Sedes",
                subtitle = "Registrar lugares (sitios) para organizar alumnos",
                icon = Icons.Default.LocationOn,
                onClick = onOpenSedes,
            )
            MenuCard(
                title = "Alumnos",
                subtitle = "Registrar ciclo, celular, correo y sede",
                icon = Icons.Default.People,
                onClick = onOpenAlumnos,
            )
            MenuCard(
                title = "Migrar de sede",
                subtitle = "Cambiar alumnos seleccionados a otra sede",
                icon = Icons.Default.SwapHoriz,
                onClick = onOpenMigrar,
            )
            MenuCard(
                title = "Nueva lista de clase",
                subtitle = "Curso, profesor, asistencia y pago de componentes",
                icon = Icons.AutoMirrored.Filled.List,
                onClick = onOpenNuevaLista,
            )
            MenuCard(
                title = "Listas guardadas",
                subtitle = "Abrir una lista para marcar asistencia y pagos",
                icon = Icons.Default.FolderOpen,
                onClick = onOpenSesiones,
            )
        }
    }
}
