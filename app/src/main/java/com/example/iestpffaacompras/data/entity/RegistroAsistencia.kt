package com.example.iestpffaacompras.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "registros_asistencia",
    foreignKeys = [
        ForeignKey(
            entity = SesionLista::class,
            parentColumns = ["id"],
            childColumns = ["sesionId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = Alumno::class,
            parentColumns = ["id"],
            childColumns = ["alumnoId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("sesionId"), Index("alumnoId")],
)
data class RegistroAsistencia(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sesionId: Long,
    val alumnoId: Long,
    val asistio: Boolean = false,
    val pagoComponentes: Boolean = false,
)
