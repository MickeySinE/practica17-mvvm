# Práctica 17 — Arquitectura MVVM, UDF y StateFlow

**Repositorio:** <https://github.com/MickeySinE/practica17-mvvm>

Gestor de Tareas Reactivo desarrollado en Kotlin con Jetpack Compose que aplica el patrón
**MVVM** (Model-View-ViewModel), **Flujo de Datos Unidireccional (UDF)** y **StateFlow**.
La pantalla administra tres estados mutuamente excluyentes (Cargando, Éxito y Error),
filtra tareas en tiempo real y conserva los datos al rotar el dispositivo.

## Características

- **Estado único e inmutable** (`TareasUiState`) como *Single Source of Truth*: listas
  filtradas y contadores se calculan al vuelo, sin duplicar información.
- **Estados sellados** (`EstadoCarga`): `Cargando`, `Exito` y `Error(mensaje)`. El
  `when` exhaustivo impide mostrar dos estados a la vez.
- **ViewModel reactivo**: `MutableStateFlow` privado + `StateFlow` público de solo
  lectura. Cada evento usa `update { it.copy(...) }` para emitir un estado nuevo.
- **UDF**: la UI solo observa el estado y envía eventos; nunca modifica el estado.
- **State Hoisting**: `TareasScreen` (con estado) conecta el ViewModel y
  `TareasContenido` (sin estado) recibe el estado y las lambdas.
- **Ciclo de vida**: `collectAsStateWithLifecycle()` detiene la recolección cuando la
  pantalla pasa a segundo plano.
- **Repositorio simulado** con `delay(1_500)` y `simularError` para probar la transición
  Cargando → Éxito y la pantalla de Error con reintento.
- **Filtros** Todas / Pendientes / Completadas aplicados sobre una lista derivada.
- **Persistencia ante rotación**: el texto escrito y las tareas sobreviven al cambio de
  configuración porque viven en el ViewModel, no en el Composable.

### Reto

- Tarjeta de estadísticas con **Total · Pendientes · Completadas** y barra de progreso,
  calculados dentro de `TareasUiState` (no en la UI).
- Botón secundario **“Limpiar completadas”** que elimina todas las tareas completadas en
  una sola operación del ViewModel (`limpiarCompletadas()`).

## Estructura del proyecto

```text
practica17/
├── app/src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/example/practica17/
│   │   ├── MainActivity.kt
│   │   ├── data/
│   │   │   ├── Tarea.kt
│   │   │   └── TareaRepository.kt
│   │   ├── presentation/
│   │   │   ├── TareasUiState.kt
│   │   │   ├── TareasViewModel.kt
│   │   │   └── TareasScreen.kt
│   │   └── ui/theme/
│   └── res/
├── capturas/                      # 10 evidencias de ejecución
├── gradle/libs.versions.toml
├── app/build.gradle.kts
└── Practica17_MVVM_Evidencias.pdf
```

## Dependencias

```kotlin
implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
implementation("androidx.compose.material:material-icons-extended")
```

## Cómo ejecutar

1. Abrir la carpeta `practica17` en Android Studio.
2. Sincronizar Gradle.
3. Ejecutar en un emulador o dispositivo con Android 7.0+ (API 24+).

## Pruebas de validación

| # | Prueba | Resultado |
|---|--------|-----------|
| 1 | Carga inicial | Indicador de progreso y mensaje “Cargando tareas…” durante 1.5 s. |
| 2 | Transición a éxito | Se muestran 3 tareas, estadísticas y barra de progreso al 33 %. |
| 3 | Agregar tareas | “Comprar leche” y “Hacer ejercicio” aparecen al final de la lista. |
| 4 | Marcar completada | El contador cambia a `Total: 5 · Pendientes: 3 · Completadas: 2`. |
| 5 | Filtros | Pendientes y Completadas muestran solo las tareas correspondientes. |
| 6 | Rotación | El texto “Texto sin agregar” se conserva en landscape. |
| 7 | Error simulado | Pantalla de error con mensaje y botón “Reintentar”. |
| 8 | Reintento | La app vuelve al estado de éxito con las tareas del repositorio. |
| 9 | Limpiar completadas | Se eliminan las completadas y los contadores se actualizan. |

## Evidencias

| Captura | Descripción |
|---------|-------------|
| ![Cargando](capturas/01_cargando.png) | Estado `Cargando` con `CircularProgressIndicator` |
| ![Éxito](capturas/02_exito.png) | Estado `Exito` con las tareas iniciales |
| ![Agregadas](capturas/03_tareas_agregadas.png) | Dos tareas nuevas agregadas desde la UI |
| ![Completada](capturas/04_tarea_completada.png) | Tarea marcada como completada y contadores actualizados |
| ![Filtro pendientes](capturas/05_filtro_pendientes.png) | Filtro `PENDIENTES` |
| ![Filtro completadas](capturas/06_filtro_completadas.png) | Filtro `COMPLETADAS` |
| ![Rotación](capturas/07_rotacion_texto.png) | Texto conservado tras rotar a landscape |
| ![Error](capturas/08_error.png) | Estado `Error` tras `simularError` |
| ![Reintento](capturas/09_reintento.png) | Recuperación con `reintentar()` |
| ![Limpiar](capturas/10_limpiar_completadas.png) | Reto: “Limpiar completadas” con estadísticas en cero |

El documento **`Practica17_MVVM_Evidencias.pdf`** contiene el reporte completo con todas
las capturas y explicaciones.
