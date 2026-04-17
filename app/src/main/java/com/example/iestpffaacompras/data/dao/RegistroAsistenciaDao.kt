package com.example.iestpffaacompras.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Update
import com.example.iestpffaacompras.data.entity.RegistroAsistencia
import kotlinx.coroutines.flow.Flow

data class RegistroConDetalle(
    val registroId: Long,
    val sesionId: Long,
    val alumnoId: Long,
    val asistio: Boolean,
    val pagoComponentes: Boolean,
    val nombreCompleto: String,
    val ciclo: String,
    val celular: String,
    val correo: String,
)

@Dao
interface RegistroAsistenciaDao {
    @Query(
        """
        SELECT r.id AS registroId, r.sesionId, r.alumnoId, r.asistio, r.pagoComponentes,
               a.nombreCompleto, a.ciclo, a.celular, a.correo
        FROM registros_asistencia r
        INNER JOIN alumnos a ON a.id = r.alumnoId
        WHERE r.sesionId = :sesionId
        ORDER BY a.nombreCompleto ASC
        """,
    )
    fun observePorSesion(sesionId: Long): Flow<List<RegistroConDetalle>>

    @Query(
        """
        SELECT r.id AS registroId, r.sesionId, r.alumnoId, r.asistio, r.pagoComponentes,
               a.nombreCompleto, a.ciclo, a.celular, a.correo
        FROM registros_asistencia r
        INNER JOIN alumnos a ON a.id = r.alumnoId
        WHERE r.sesionId = :sesionId
        ORDER BY a.nombreCompleto ASC
        """,
    )
    suspend fun getPorSesion(sesionId: Long): List<RegistroConDetalle>

    @Update
    suspend fun update(registro: RegistroAsistencia)

    @Query("SELECT * FROM registros_asistencia WHERE id = :id")
    suspend fun getById(id: Long): RegistroAsistencia?
}
