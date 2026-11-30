package com.example.practica17.presentation

import com.example.practica17.data.Tarea

/**
 * Filtros disponibles para la lista de tareas.
 */
enum class FiltroTarea(val etiqueta: String) {
    TODAS("Todas"),
    PENDIENTES("Pendientes"),
    COMPLETADAS("Completadas")
}

/**
 * Estados mutuamente excluyentes de la pantalla.
 * El compilador obliga a atender los tres casos en la interfaz.
 */
sealed interface EstadoCarga {
    data object Cargando : EstadoCarga
    data object Exito : EstadoCarga
    data class Error(val mensaje: String) : EstadoCarga
}

/**
 * Estado único e inmutable de la pantalla (Single Source of Truth).
 * Las listas derivadas y los contadores se calculan al vuelo: no se duplican en memoria.
 */
data class TareasUiState(
    val tareas: List<Tarea> = emptyList(),
    val filtroActivo: FiltroTarea = FiltroTarea.TODAS,
    val estadoCarga: EstadoCarga = EstadoCarga.Cargando,
    val nuevaTarea: String = ""
) {
    val tareasFiltradas: List<Tarea>
        get() = when (filtroActivo) {
            FiltroTarea.TODAS -> tareas
            FiltroTarea.PENDIENTES -> tareas.filter { !it.completada }
            FiltroTarea.COMPLETADAS -> tareas.filter { it.completada }
        }

    // Reto: estadísticas derivadas, sin calcularlas dentro del Composable.
    val totalTareas: Int get() = tareas.size
    val totalPendientes: Int get() = tareas.count { !it.completada }
    val totalCompletadas: Int get() = tareas.count { it.completada }

    val progreso: Float
        get() = if (totalTareas == 0) 0f else totalCompletadas.toFloat() / totalTareas
}
