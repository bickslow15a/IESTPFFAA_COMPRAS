package com.example.iestpffaacompras.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.iestpffaacompras.data.dao.AlumnoDao
import com.example.iestpffaacompras.data.dao.RegistroAsistenciaDao
import com.example.iestpffaacompras.data.dao.SedeDao
import com.example.iestpffaacompras.data.dao.SesionDao
import com.example.iestpffaacompras.data.entity.Alumno
import com.example.iestpffaacompras.data.entity.RegistroAsistencia
import com.example.iestpffaacompras.data.entity.Sede
import com.example.iestpffaacompras.data.entity.SesionLista

@Database(
    entities = [Sede::class, Alumno::class, SesionLista::class, RegistroAsistencia::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sedeDao(): SedeDao
    abstract fun alumnoDao(): AlumnoDao
    abstract fun sesionDao(): SesionDao
    abstract fun registroAsistenciaDao(): RegistroAsistenciaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "iestpffa_compras.db",
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
