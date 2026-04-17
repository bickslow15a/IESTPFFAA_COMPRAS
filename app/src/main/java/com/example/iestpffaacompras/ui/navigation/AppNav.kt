package com.example.iestpffaacompras.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.iestpffaacompras.ComprasApplication
import com.example.iestpffaacompras.ui.ComprasViewModel
import com.example.iestpffaacompras.ui.screens.AlumnosScreen
import com.example.iestpffaacompras.ui.screens.AsistenciaScreen
import com.example.iestpffaacompras.ui.screens.HomeScreen
import com.example.iestpffaacompras.ui.screens.MigrarScreen
import com.example.iestpffaacompras.ui.screens.NuevaListaScreen
import com.example.iestpffaacompras.ui.screens.SedesScreen
import com.example.iestpffaacompras.ui.screens.SesionesListScreen

object Routes {
    const val HOME = "home"
    const val SEDES = "sedes"
    const val ALUMNOS = "alumnos"
    const val MIGRAR = "migrar"
    const val NUEVA_LISTA = "nueva_lista"
    const val SESIONES = "sesiones"
    const val ASISTENCIA = "asistencia/{sesionId}"

    fun asistencia(sesionId: Long) = "asistencia/$sesionId"
}

@Composable
fun ComprasNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val app = LocalContext.current.applicationContext as ComprasApplication
    val viewModel: ComprasViewModel = viewModel(factory = ComprasViewModel.factory(app.repository))

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier,
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onOpenSedes = { navController.navigate(Routes.SEDES) },
                onOpenAlumnos = { navController.navigate(Routes.ALUMNOS) },
                onOpenMigrar = { navController.navigate(Routes.MIGRAR) },
                onOpenNuevaLista = { navController.navigate(Routes.NUEVA_LISTA) },
                onOpenSesiones = { navController.navigate(Routes.SESIONES) },
            )
        }
        composable(Routes.SEDES) {
            SedesScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.ALUMNOS) {
            AlumnosScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.MIGRAR) {
            MigrarScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.NUEVA_LISTA) {
            NuevaListaScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onListaCreada = { id -> navController.navigate(Routes.asistencia(id)) },
            )
        }
        composable(Routes.SESIONES) {
            SesionesListScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onOpenSesion = { id -> navController.navigate(Routes.asistencia(id)) },
            )
        }
        composable(
            route = Routes.ASISTENCIA,
            arguments = listOf(navArgument("sesionId") { type = NavType.LongType }),
        ) { entry ->
            val sesionId = entry.arguments?.getLong("sesionId") ?: return@composable
            AsistenciaScreen(
                sesionId = sesionId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
