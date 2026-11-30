package com.example.practica17.data

/**
 * Modelo inmutable de una tarea.
 * La capa data no conoce nada de pantallas ni de Compose.
 */
data class Tarea(
    val id: Int,
    val titulo: String,
    val completada: Boolean = false
)
