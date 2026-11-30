package com.example.cinemora.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MiListaDao {
    @Query("SELECT * FROM mi_lista ORDER BY agregado_en DESC")
    fun observarContenidos(): Flow<List<MiListaEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun agregar(contenido: MiListaEntity)

    @Query("DELETE FROM mi_lista WHERE id = :id AND tipo = :tipo")
    suspend fun quitar(id: Int, tipo: String)
}
