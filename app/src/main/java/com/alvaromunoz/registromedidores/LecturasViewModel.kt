package com.alvaromunoz.registromedidores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Gestiona las lecturas y conecta el DAO con la interfaz.
class LecturasViewModel(
    private val lecturaDao: LecturaDao
) : ViewModel() {

    // Mantiene actualizada la lista de mediciones almacenadas.
    val lecturas: StateFlow<List<LecturaEntity>> =
        lecturaDao.obtenerLecturas().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Guarda una nueva medición mediante una corrutina.
    fun guardarLectura(
        tipo: String,
        valor: Double,
        unidad: String,
        fecha: String
    ) {
        viewModelScope.launch {

            val nuevaLectura = LecturaEntity(
                tipo = tipo,
                valor = valor,
                unidad = unidad,
                fecha = fecha
            )

            lecturaDao.insertarLectura(nuevaLectura)
        }
    }
}
