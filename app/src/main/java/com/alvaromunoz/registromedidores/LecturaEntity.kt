package com.alvaromunoz.registromedidores

import androidx.room.Entity
import androidx.room.PrimaryKey

// Representa cada lectura almacenada en la tabla SQLite.
@Entity(tableName = "lecturas")
data class LecturaEntity(

    // Identificador único generado automáticamente por Room.
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Servicio registrado: Agua, Electricidad o Gas.
    val tipo: String,

    // Valor indicado por el medidor.
    val valor: Double,

    // Unidad de medida: m³ o kWh.
    val unidad: String,

    // Fecha de registro de la medición.
    val fecha: String
)

