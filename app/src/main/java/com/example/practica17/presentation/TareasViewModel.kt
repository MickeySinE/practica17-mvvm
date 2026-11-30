package com.example.practica17.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica17.data.Tarea
import com.example.practica17.data.TareaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel: única fuente de verdad de la pantalla.
 *
 * - _uiState es privado y mutable: solo el ViewModel puede modificarlo.
 * - uiState es público y de solo lectura: la vista únicamente lo observa.
 * - Cada cambio usa update { it.copy(...) } para emitir un nuevo estado inmutable.
 */
class TareasViewModel : ViewModel() {

    private val repository = TareaRepository()

    private val _uiState = MutableStateFlow(TareasUiState())
    val uiState: StateFlow<TareasUiState> = _uiState.asStateFlow()

    private var cargaJob: Job? = null

    init {
        cargarTareas()
    }

    fun cargarTareas(simularError: Boolean = false) {
        cargaJob?.cancel()
        cargaJob = viewModelScope.launch {
            _uiState.update { it.copy(estadoCarga = EstadoCarga.Cargando) }
            try {
                val tareas = repository.obtenerTareas(simularError)
                _uiState.update {
                    it.copy(tareas = tareas, estadoCarga = EstadoCarga.Exito)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        estadoCarga = EstadoCarga.Error(
                            e.message ?: "Ocurrió un error inesperado."
                        )
                    )
                }
            }
        }
    }

    fun actualizarNuevaTarea(texto: String) {
        _uiState.update { it.copy(nuevaTarea = texto) }
    }

    fun agregarTarea() {
        val texto = _uiState.value.nuevaTarea.trim()
        if (texto.isEmpty()) return

        _uiState.update { estado ->
            val nuevoId = (estado.tareas.maxOfOrNull { it.id } ?: 0) + 1
            estado.copy(
                tareas = estado.tareas + Tarea(id = nuevoId, titulo = texto),
                nuevaTarea = "",
                // Si el filtro activo es "Completadas", la nueva tarea no se vería.
                filtroActivo = if (estado.filtroActivo == FiltroTarea.COMPLETADAS) {
                    FiltroTarea.TODAS
                } else {
                    estado.filtroActivo
                }
            )
        }
    }

    fun alternarTarea(id: Int) {
        _uiState.update { estado ->
            estado.copy(
                tareas = estado.tareas.map { tarea ->
                    if (tarea.id == id) tarea.copy(completada = !tarea.completada) else tarea
                }
            )
        }
    }

    fun eliminarTarea(id: Int) {
        _uiState.update { estado ->
            estado.copy(tareas = estado.tareas.filterNot { it.id == id })
        }
    }

    fun cambiarFiltro(filtro: FiltroTarea) {
        _uiState.update { it.copy(filtroActivo = filtro) }
    }

    fun simularError() {
        cargarTareas(simularError = true)
    }

    fun reintentar() {
        cargarTareas()
    }

    /**
     * Reto: elimina todas las tareas completadas en una sola operación.
     */
    fun limpiarCompletadas() {
        _uiState.update { estado ->
            estado.copy(tareas = estado.tareas.filterNot { it.completada })
        }
    }
}
