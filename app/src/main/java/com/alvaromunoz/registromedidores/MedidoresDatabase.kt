package com.alvaromunoz.registromedidores

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Configura la base de datos SQLite mediante Room.
@Database(
    entities = [LecturaEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MedidoresDatabase : RoomDatabase() {

    // Proporciona acceso a las operaciones del DAO.
    abstract fun lecturaDao(): LecturaDao

    companion object {

        // Mantiene una única instancia de la base de datos.
        @Volatile
        private var INSTANCE: MedidoresDatabase? = null

        fun obtenerDatabase(context: Context): MedidoresDatabase {

            return INSTANCE ?: synchronized(this) {

                // Crea o recupera la base de datos existente.
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    MedidoresDatabase::class.java,
                    "medidores_database"
                ).build()

                INSTANCE = instancia
                instancia
            }
        }
    }
}
