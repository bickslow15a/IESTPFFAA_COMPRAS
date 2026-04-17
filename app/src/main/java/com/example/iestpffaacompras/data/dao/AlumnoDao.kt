package com.example.iestpffaacompras.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.iestpffaacompras.data.entity.Alumno
import kotlinx.coroutines.flow.Flow

@Dao
interface AlumnoDao {
    @Query("SELECT * FROM alumnos ORDER BY nombreCompleto ASC")
    fun observeAll(): Flow<List<Alumno>>

    @Query("SELECT * FROM alumnos WHERE sedeId = :sedeId ORDER BY nombreCompleto ASC")
    fun observeBySede(sedeId: Long): Flow<List<Alumno>>

    @Query("SELECT * FROM alumnos WHERE sedeId = :sedeId AND ciclo = :ciclo ORDER BY nombreCompleto ASC")
    fun observeBySedeYCiclo(sedeId: Long, ciclo: String): Flow<List<Alumno>>

    @Query("SELECT * FROM alumnos WHERE sedeId = :sedeId AND ciclo = :ciclo ORDER BY nombreCompleto ASC")
    suspend fun getBySedeYCiclo(sedeId: Long, ciclo: String): List<Alumno>

    @Query("SELECT DISTINCT ciclo FROM alumnos WHERE sedeId = :sedeId ORDER BY ciclo ASC")
    fun observeCiclosPorSede(sedeId: Long): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(alumno: Alumno): Long

    @Update
    suspend fun update(alumno: Alumno)

    @Delete
    suspend fun delete(alumno: Alumno)

    @Query("UPDATE alumnos SET sedeId = :nuevaSedeId WHERE id IN (:ids)")
    suspend fun migrarASede(ids: List<Long>, nuevaSedeId: Long)
}
