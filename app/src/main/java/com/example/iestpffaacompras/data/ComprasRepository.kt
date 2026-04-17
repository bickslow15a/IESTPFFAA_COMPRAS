package com.example.iestpffaacompras.data

import com.example.iestpffaacompras.data.dao.RegistroConDetalle
import com.example.iestpffaacompras.data.dao.SesionListItem
import com.example.iestpffaacompras.data.entity.Alumno
import com.example.iestpffaacompras.data.entity.RegistroAsistencia
import com.example.iestpffaacompras.data.entity.Sede
import com.example.iestpffaacompras.data.entity.SesionLista
import kotlinx.coroutines.flow.Flow

class ComprasRepository(private val db: AppDatabase) {
    private val sedeDao = db.sedeDao()
    private val alumnoDao = db.alumnoDao()
    private val sesionDao = db.sesionDao()
    private val registroDao = db.registroAsistenciaDao()

    fun observeSedes(): Flow<List<Sede>> = sedeDao.observeAll()

    suspend fun insertSede(nombre: String): Long = sedeDao.insert(Sede(nombre = nombre.trim()))

    suspend fun updateSede(sede: Sede) = sedeDao.update(sede)

    suspend fun deleteSede(sede: Sede) = sedeDao.delete(sede)

    fun observeAlumnos(): Flow<List<Alumno>> = alumnoDao.observeAll()

    fun observeAlumnosPorSede(sedeId: Long): Flow<List<Alumno>> = alumnoDao.observeBySede(sedeId)

    fun observeCiclosPorSede(sedeId: Long): Flow<List<String>> = alumnoDao.observeCiclosPorSede(sedeId)

    suspend fun insertAlumno(
        nombreCompleto: String,
        ciclo: String,
        sedeId: Long,
        celular: String,
        correo: String,
    ): Long {
        return alumnoDao.insert(
            Alumno(
                nombreCompleto = nombreCompleto.trim(),
                ciclo = ciclo.trim(),
                sedeId = sedeId,
                celular = celular.trim(),
                correo = correo.trim(),
            ),
        )
    }

    suspend fun updateAlumno(alumno: Alumno) = alumnoDao.update(alumno)

    suspend fun deleteAlumno(alumno: Alumno) = alumnoDao.delete(alumno)

    suspend fun migrarAlumnos(ids: List<Long>, nuevaSedeId: Long) {
        if (ids.isEmpty()) return
        alumnoDao.migrarASede(ids, nuevaSedeId)
    }

    fun observeSesiones(): Flow<List<SesionListItem>> = sesionDao.observeSesionesConSede()

    suspend fun crearSesionConRegistros(
        sedeId: Long,
        ciclo: String,
        nombreCurso: String,
        nombreProfesor: String,
    ): Long {
        val alumnos = alumnoDao.getBySedeYCiclo(sedeId, ciclo)
        require(alumnos.isNotEmpty()) { "NO_HAY_ALUMNOS" }

        val sesionId = sesionDao.insertSesion(
            SesionLista(
                sedeId = sedeId,
                ciclo = ciclo.trim(),
                nombreCurso = nombreCurso.trim(),
                nombreProfesor = nombreProfesor.trim(),
            ),
        )
        val registros = alumnos.map { a ->
            RegistroAsistencia(sesionId = sesionId, alumnoId = a.id)
        }
        sesionDao.insertRegistros(registros)
        return sesionId
    }

    suspend fun getSesion(id: Long): SesionLista? = sesionDao.getSesionById(id)

    suspend fun deleteSesion(sesion: SesionLista) = sesionDao.deleteSesion(sesion)

    fun observeRegistros(sesionId: Long): Flow<List<RegistroConDetalle>> =
        registroDao.observePorSesion(sesionId)

    suspend fun getRegistrosParaExport(sesionId: Long): List<RegistroConDetalle> =
        registroDao.getPorSesion(sesionId)

    suspend fun actualizarAsistencia(registroId: Long, asistio: Boolean) {
        val r = registroDao.getById(registroId) ?: return
        registroDao.update(r.copy(asistio = asistio))
    }

    suspend fun actualizarPago(registroId: Long, pago: Boolean) {
        val r = registroDao.getById(registroId) ?: return
        registroDao.update(r.copy(pagoComponentes = pago))
    }
}
