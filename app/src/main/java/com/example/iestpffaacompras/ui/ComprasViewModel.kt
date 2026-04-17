package com.example.iestpffaacompras.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.iestpffaacompras.data.ComprasRepository
import com.example.iestpffaacompras.data.dao.SesionListItem
import com.example.iestpffaacompras.data.entity.Alumno
import com.example.iestpffaacompras.data.entity.Sede
import com.example.iestpffaacompras.data.entity.SesionLista
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ComprasViewModel(private val repository: ComprasRepository) : ViewModel() {
    val sedes: StateFlow<List<Sede>> = repository.observeSedes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alumnos: StateFlow<List<Alumno>> = repository.observeAlumnos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sesiones: StateFlow<List<SesionListItem>> = repository.observeSesiones()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun alumnosPorSedeFlow(sedeId: Long) = repository.observeAlumnosPorSede(sedeId)

    fun ciclosPorSedeFlow(sedeId: Long) = repository.observeCiclosPorSede(sedeId)

    fun insertSede(nombre: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                if (nombre.isBlank()) {
                    onResult("Ingrese el nombre de la sede.")
                    return@launch
                }
                repository.insertSede(nombre)
                onResult(null)
            } catch (e: Exception) {
                onResult(e.message)
            }
        }
    }

    fun updateSede(sede: Sede, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                repository.updateSede(sede)
                onResult(null)
            } catch (e: Exception) {
                onResult(e.message)
            }
        }
    }

    fun deleteSede(sede: Sede, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteSede(sede)
                onResult(null)
            } catch (e: Exception) {
                onResult(e.message)
            }
        }
    }

    fun insertAlumno(
        nombreCompleto: String,
        ciclo: String,
        sedeId: Long,
        celular: String,
        correo: String,
        onResult: (String?) -> Unit,
    ) {
        viewModelScope.launch {
            try {
                if (nombreCompleto.isBlank() || ciclo.isBlank()) {
                    onResult("Nombre y ciclo son obligatorios.")
                    return@launch
                }
                if (sedeId <= 0) {
                    onResult("Seleccione una sede.")
                    return@launch
                }
                repository.insertAlumno(nombreCompleto, ciclo, sedeId, celular, correo)
                onResult(null)
            } catch (e: Exception) {
                onResult(e.message)
            }
        }
    }

    fun updateAlumno(alumno: Alumno, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                repository.updateAlumno(alumno)
                onResult(null)
            } catch (e: Exception) {
                onResult(e.message)
            }
        }
    }

    fun deleteAlumno(alumno: Alumno, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteAlumno(alumno)
                onResult(null)
            } catch (e: Exception) {
                onResult(e.message)
            }
        }
    }

    fun migrarAlumnos(ids: List<Long>, nuevaSedeId: Long, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                if (ids.isEmpty()) {
                    onResult("Seleccione al menos un alumno.")
                    return@launch
                }
                if (nuevaSedeId <= 0) {
                    onResult("Seleccione la sede de destino.")
                    return@launch
                }
                repository.migrarAlumnos(ids, nuevaSedeId)
                onResult(null)
            } catch (e: Exception) {
                onResult(e.message)
            }
        }
    }

    fun crearSesion(
        sedeId: Long,
        ciclo: String,
        nombreCurso: String,
        nombreProfesor: String,
        onResult: (Result<Long>) -> Unit,
    ) {
        viewModelScope.launch {
            try {
                if (sedeId <= 0) {
                    onResult(Result.failure(IllegalArgumentException("Seleccione una sede.")))
                    return@launch
                }
                if (ciclo.isBlank() || nombreCurso.isBlank() || nombreProfesor.isBlank()) {
                    onResult(Result.failure(IllegalArgumentException("Complete ciclo, curso y profesor.")))
                    return@launch
                }
                val id = repository.crearSesionConRegistros(sedeId, ciclo, nombreCurso, nombreProfesor)
                onResult(Result.success(id))
            } catch (e: IllegalArgumentException) {
                if (e.message == "NO_HAY_ALUMNOS") {
                    onResult(Result.failure(Exception("No hay alumnos registrados para esa sede y ciclo.")))
                } else {
                    onResult(Result.failure(e))
                }
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }

    suspend fun getSesion(id: Long): SesionLista? = repository.getSesion(id)

    fun deleteSesion(sesion: SesionLista, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteSesion(sesion)
                onResult(null)
            } catch (e: Exception) {
                onResult(e.message)
            }
        }
    }

    fun observeRegistros(sesionId: Long) = repository.observeRegistros(sesionId)

    suspend fun getRegistrosExport(sesionId: Long) = repository.getRegistrosParaExport(sesionId)

    fun setAsistencia(registroId: Long, valor: Boolean) {
        viewModelScope.launch {
            repository.actualizarAsistencia(registroId, valor)
        }
    }

    fun setPago(registroId: Long, valor: Boolean) {
        viewModelScope.launch {
            repository.actualizarPago(registroId, valor)
        }
    }

    companion object {
        fun factory(repository: ComprasRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return ComprasViewModel(repository) as T
            }
        }
    }
}
