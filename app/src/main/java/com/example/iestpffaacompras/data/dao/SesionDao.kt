package com.example.iestpffaacompras.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.iestpffaacompras.data.entity.RegistroAsistencia
import com.example.iestpffaacompras.data.entity.SesionLista
import kotlinx.coroutines.flow.Flow

data class SesionListItem(
    val id: Long,
    val sedeId: Long,
    val sedeNombre: String,
    val ciclo: String,
    val nombreCurso: String,
    val nombreProfesor: String,
    val fechaCreacion: Long,
)

@Dao
interface SesionDao {
    @Query(
        """
        SELECT s.id, s.sedeId, sed.nombre AS sedeNombre, s.ciclo, s.nombreCurso, s.nombreProfesor, s.fechaCreacion
        FROM sesiones_lista s
        INNER JOIN sedes sed ON sed.id = s.sedeId
        ORDER BY s.fechaCreacion DESC
        """,
    )
    fun observeSesionesConSede(): Flow<List<SesionListItem>>

    @Query("SELECT * FROM sesiones_lista WHERE id = :id")
    suspend fun getSesionById(id: Long): SesionLista?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSesion(sesion: SesionLista): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegistros(registros: List<RegistroAsistencia>)

    @Delete
    suspend fun deleteSesion(sesion: SesionLista)
}
