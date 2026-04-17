package com.example.iestpffaacompras.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.iestpffaacompras.data.entity.Sede
import kotlinx.coroutines.flow.Flow

@Dao
interface SedeDao {
    @Query("SELECT * FROM sedes ORDER BY nombre ASC")
    fun observeAll(): Flow<List<Sede>>

    @Query("SELECT * FROM sedes ORDER BY nombre ASC")
    suspend fun getAll(): List<Sede>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(sede: Sede): Long

    @Update
    suspend fun update(sede: Sede)

    @Delete
    suspend fun delete(sede: Sede)
}
