package com.example.practica17.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.practica17.data.Tarea

/**
 * Componente CON estado (Stateful): conecta el ViewModel con la UI.
 * Aplica collectAsStateWithLifecycle() para detener la recolección en segundo plano.
 */
@Composable
fun TareasScreen(viewModel: TareasViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TareasContenido(
        uiState = uiState,
        onNuevaTareaChange = viewModel::actualizarNuevaTarea,
        onAgregarTarea = viewModel::agregarTarea,
        onAlternarTarea = viewModel::alternarTarea,
        onEliminarTarea = viewModel::eliminarTarea,
        onCambiarFiltro = viewModel::cambiarFiltro,
        onSimularError = viewModel::simularError,
        onReintentar = viewModel::reintentar,
        onLimpiarCompletadas = viewModel::limpiarCompletadas
    )
}

/**
 * Componente SIN estado (Stateless): no conoce al ViewModel.
 * Solo recibe el estado inmutable y lambdas de eventos (State Hoisting).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TareasContenido(
    uiState: TareasUiState,
    onNuevaTareaChange: (String) -> Unit,
    onAgregarTarea: () -> Unit,
    onAlternarTarea: (Int) -> Unit,
    onEliminarTarea: (Int) -> Unit,
    onCambiarFiltro: (FiltroTarea) -> Unit,
    onSimularError: () -> Unit,
    onReintentar: () -> Unit,
    onLimpiarCompletadas: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Gestor de Tareas",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "MVVM · StateFlow · UDF",
                            fontSize = 12.sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onSimularError) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Simular error de red",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        when (val estado = uiState.estadoCarga) {
            EstadoCarga.Cargando -> PantallaCargando(
                modifier = Modifier.padding(innerPadding)
            )

            is EstadoCarga.Error -> PantallaError(
                mensaje = estado.mensaje,
                onReintentar = onReintentar,
                modifier = Modifier.padding(innerPadding)
            )

            EstadoCarga.Exito -> PantallaExito(
                uiState = uiState,
                onNuevaTareaChange = onNuevaTareaChange,
                onAgregarTarea = onAgregarTarea,
                onAlternarTarea = onAlternarTarea,
                onEliminarTarea = onEliminarTarea,
                onCambiarFiltro = onCambiarFiltro,
                onLimpiarCompletadas = onLimpiarCompletadas,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun PantallaCargando(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(56.dp),
            strokeWidth = 4.dp
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Cargando tareas...",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Consultando el repositorio simulado",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PantallaError(
    mensaje: String,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CloudOff,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No se pudieron cargar las tareas",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = mensaje,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onReintentar,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.height(50.dp)
        ) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Reintentar", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun PantallaExito(
    uiState: TareasUiState,
    onNuevaTareaChange: (String) -> Unit,
    onAgregarTarea: () -> Unit,
    onAlternarTarea: (Int) -> Unit,
    onEliminarTarea: (Int) -> Unit,
    onCambiarFiltro: (FiltroTarea) -> Unit,
    onLimpiarCompletadas: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TarjetaResumen(
                uiState = uiState,
                onLimpiarCompletadas = onLimpiarCompletadas
            )
        }

        item {
            FilaNuevaTarea(
                uiState = uiState,
                onNuevaTareaChange = onNuevaTareaChange,
                onAgregarTarea = onAgregarTarea
            )
        }

        item {
            FilaFiltros(
                filtroActivo = uiState.filtroActivo,
                onCambiarFiltro = onCambiarFiltro
            )
        }

        if (uiState.tareasFiltradas.isEmpty()) {
            item { EstadoVacio(filtroActivo = uiState.filtroActivo) }
        } else {
            items(
                items = uiState.tareasFiltradas,
                key = { it.id }
            ) { tarea ->
                TareaItem(
                    tarea = tarea,
                    onToggle = { onAlternarTarea(tarea.id) },
                    onDelete = { onEliminarTarea(tarea.id) }
                )
            }
        }

        item {
            Text(
                text = "MVVM · UDF · StateFlow · collectAsStateWithLifecycle()",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TarjetaResumen(
    uiState: TareasUiState,
    onLimpiarCompletadas: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RESUMEN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                TextButton(
                    onClick = onLimpiarCompletadas,
                    enabled = uiState.totalCompletadas > 0,
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Limpiar completadas",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Total: ${uiState.totalTareas}  |  Pendientes: ${uiState.totalPendientes}  |  Completadas: ${uiState.totalCompletadas}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { uiState.progreso },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${(uiState.progreso * 100).toInt()}% completado",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun FilaNuevaTarea(
    uiState: TareasUiState,
    onNuevaTareaChange: (String) -> Unit,
    onAgregarTarea: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val agregarYLimpiarFoco = {
        onAgregarTarea()
        focusManager.clearFocus()
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = uiState.nuevaTarea,
            onValueChange = onNuevaTareaChange,
            modifier = Modifier.weight(1f),
            label = { Text("Nueva tarea") },
            placeholder = { Text("Ej. Estudiar MVVM") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { agregarYLimpiarFoco() })
        )
        Spacer(modifier = Modifier.width(10.dp))
        FilledIconButton(
            onClick = agregarYLimpiarFoco,
            enabled = uiState.nuevaTarea.isNotBlank(),
            modifier = Modifier.size(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Agregar tarea"
            )
        }
    }
}

@Composable
private fun FilaFiltros(
    filtroActivo: FiltroTarea,
    onCambiarFiltro: (FiltroTarea) -> Unit
) {
    Column {
        Text(
            text = "FILTRAR POR",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FiltroTarea.entries.forEach { filtro ->
                FilterChip(
                    selected = filtroActivo == filtro,
                    onClick = { onCambiarFiltro(filtro) },
                    label = { Text(filtro.etiqueta) },
                    leadingIcon = if (filtroActivo == filtro) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        null
                    }
                )
            }
        }
    }
}

@Composable
private fun TareaItem(
    tarea: Tarea,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (tarea.completada) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = tarea.completada,
                onCheckedChange = { onToggle() }
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 10.dp)
            ) {
                Text(
                    text = tarea.titulo,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (tarea.completada) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    },
                    color = if (tarea.completada) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = if (tarea.completada) "Completada" else "Pendiente",
                    fontSize = 11.sp,
                    color = if (tarea.completada) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar ${tarea.titulo}",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EstadoVacio(filtroActivo: FiltroTarea) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.TaskAlt,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "No hay tareas en este filtro",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = when (filtroActivo) {
                FiltroTarea.COMPLETADAS -> "Marca una tarea como completada para verla aquí."
                FiltroTarea.PENDIENTES -> "Todas las tareas están completadas."
                FiltroTarea.TODAS -> "Agrega tu primera tarea con el campo de arriba."
            },
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
