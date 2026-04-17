package com.example.iestpffaacompras.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sedes")
data class Sede(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
)
