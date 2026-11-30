package com.example.practica17.data

import kotlinx.coroutines.delay
import java.io.IOException

/**
 * Fuente de datos simulada. En un proyecto real aquí se consultaría Room o una API REST.
 * El delay permite observar la transición Cargando -> Exito.
 * El parámetro simularError permite probar la pantalla de Error y el reintento.
 */
class TareaRepository {

    suspend fun obtenerTareas(simularError: Boolean = false): List<Tarea> {
        delay(1_500)

        if (simularError) {
            throw IOException("No se pudo conectar con el servidor. Revisa tu conexión.")
        }

        return listOf(
            Tarea(id = 1, titulo = "Estudiar el patrón MVVM"),
            Tarea(id = 2, titulo = "Practicar StateFlow y UDF", completada = true),
            Tarea(id = 3, titulo = "Subir la práctica a GitHub")
        )
    }
}
