package com.example.iestpffaacompras.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sesiones_lista",
    foreignKeys = [
        ForeignKey(
            entity = Sede::class,
            parentColumns = ["id"],
            childColumns = ["sedeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("sedeId")],
)
data class SesionLista(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sedeId: Long,
    val ciclo: String,
    val nombreCurso: String,
    val nombreProfesor: String,
    val fechaCreacion: Long = System.currentTimeMillis(),
)
