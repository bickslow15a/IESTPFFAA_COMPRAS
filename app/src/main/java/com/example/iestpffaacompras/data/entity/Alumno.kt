package com.example.iestpffaacompras.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "alumnos",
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
data class Alumno(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombreCompleto: String,
    val ciclo: String,
    val sedeId: Long,
    val celular: String,
    val correo: String,
)
