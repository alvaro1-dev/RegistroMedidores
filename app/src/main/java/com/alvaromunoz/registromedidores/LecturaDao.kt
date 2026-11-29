package com.alvaromunoz.registromedidores

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LecturaDao {

    // Guarda una nueva medición en la base de datos.
    @Insert
    suspend fun insertarLectura(lectura: LecturaEntity)

    // Recupera las lecturas y las ordena de más reciente a más antigua.
    // Flow permite observar automáticamente los cambios realizados.
    @Query("SELECT * FROM lecturas ORDER BY id DESC")
    fun obtenerLecturas(): Flow<List<LecturaEntity>>
}

