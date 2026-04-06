package com.dutech.kioskoauthmanager.presentation.Reporte

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dutech.kioskoauthmanager.domain.model.ReporteProducto
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Producto.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para los reportes de productos.
 *
 * Este ViewModel maneja todas las operaciones de reportes de productos:
 * - Reporte de hoy
 * - Reporte de ayer
 * - Reporte de la semana
 * - Reporte del mes
 * - Reporte del año
 * - Reporte personalizable (rango de fechas)
 *
 * MVVM Pattern: El ViewModel expone estados observables (StateFlow)
 * y funciones para que la UI interactúe con la lógica de negocio.
 *
 * @param obtenerReporteProductosHoyUseCase Caso de uso para reporte de hoy
 * @param obtenerReporteProductosAyerUseCase Caso de uso para reporte de ayer
 * @param obtenerReporteProductosSemanaUseCase Caso de uso para reporte de semana
 * @param obtenerReporteProductosMesUseCase Caso de uso para reporte de mes
 * @param obtenerReporteProductosAnioUseCase Caso de uso para reporte de año
 * @param obtenerReporteProductosPersonalizableUseCase Caso de uso para reporte personalizable
 */
class ReporteProductoViewModel(
    private val obtenerReporteProductosHoyUseCase: ObtenerReporteProductosHoyUseCase,
    private val obtenerReporteProductosAyerUseCase: ObtenerReporteProductosAyerUseCase,
    private val obtenerReporteProductosSemanaUseCase: ObtenerReporteProductosSemanaUseCase,
    private val obtenerReporteProductosMesUseCase: ObtenerReporteProductosMesUseCase,
    private val obtenerReporteProductosAnioUseCase: ObtenerReporteProductosAnioUseCase,
    private val obtenerReporteProductosPersonalizableUseCase: ObtenerReporteProductosPersonalizableUseCase
) : ViewModel() {

    // ==================== ESTADO DE REPORTE ====================

    /**
     * Estado privado mutable del reporte de productos.
     */
    private val _estadoReporte = MutableStateFlow<EstadoReporteProducto>(EstadoReporteProducto.Inicial)

    /**
     * Estado público inmutable del reporte de productos.
     */
    val estadoReporte: StateFlow<EstadoReporteProducto> = _estadoReporte.asStateFlow()

    // ==================== ESTADO DE PERIODO SELECCIONADO ====================

    /**
     * Periodo seleccionado para mostrar el reporte.
     */
    private val _periodoSeleccionado = MutableStateFlow(PeriodoReporte.HOY)

    /**
     * Estado público del periodo seleccionado.
     */
    val periodoSeleccionado: StateFlow<PeriodoReporte> = _periodoSeleccionado.asStateFlow()

    // ==================== FUNCIONES DE CARGA ====================

    /**
     * Carga el reporte de productos de HOY.
     */
    fun cargarReporteHoy() {
        viewModelScope.launch {
            _estadoReporte.value = EstadoReporteProducto.Cargando
            _periodoSeleccionado.value = PeriodoReporte.HOY

            val resultado = obtenerReporteProductosHoyUseCase()

            _estadoReporte.value = when {
                resultado.isSuccess -> {
                    val reportes = resultado.getOrNull() ?: emptyList()
                    EstadoReporteProducto.Exitoso(reportes)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar reporte de hoy"
                    EstadoReporteProducto.Error(mensaje)
                }
                else -> EstadoReporteProducto.Error("Estado inesperado")
            }
        }
    }

    /**
     * Carga el reporte de productos de AYER.
     */
    fun cargarReporteAyer() {
        viewModelScope.launch {
            _estadoReporte.value = EstadoReporteProducto.Cargando
            _periodoSeleccionado.value = PeriodoReporte.AYER

            val resultado = obtenerReporteProductosAyerUseCase()

            _estadoReporte.value = when {
                resultado.isSuccess -> {
                    val reportes = resultado.getOrNull() ?: emptyList()
                    EstadoReporteProducto.Exitoso(reportes)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar reporte de ayer"
                    EstadoReporteProducto.Error(mensaje)
                }
                else -> EstadoReporteProducto.Error("Estado inesperado")
            }
        }
    }

    /**
     * Carga el reporte de productos de la SEMANA.
     */
    fun cargarReporteSemana() {
        viewModelScope.launch {
            _estadoReporte.value = EstadoReporteProducto.Cargando
            _periodoSeleccionado.value = PeriodoReporte.SEMANA

            val resultado = obtenerReporteProductosSemanaUseCase()

            _estadoReporte.value = when {
                resultado.isSuccess -> {
                    val reportes = resultado.getOrNull() ?: emptyList()
                    EstadoReporteProducto.Exitoso(reportes)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar reporte de la semana"
                    EstadoReporteProducto.Error(mensaje)
                }
                else -> EstadoReporteProducto.Error("Estado inesperado")
            }
        }
    }

    /**
     * Carga el reporte de productos del MES.
     */
    fun cargarReporteMes() {
        viewModelScope.launch {
            _estadoReporte.value = EstadoReporteProducto.Cargando
            _periodoSeleccionado.value = PeriodoReporte.MES

            val resultado = obtenerReporteProductosMesUseCase()

            _estadoReporte.value = when {
                resultado.isSuccess -> {
                    val reportes = resultado.getOrNull() ?: emptyList()
                    EstadoReporteProducto.Exitoso(reportes)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar reporte del mes"
                    EstadoReporteProducto.Error(mensaje)
                }
                else -> EstadoReporteProducto.Error("Estado inesperado")
            }
        }
    }

    /**
     * Carga el reporte de productos del AÑO.
     */
    fun cargarReporteAnio() {
        viewModelScope.launch {
            _estadoReporte.value = EstadoReporteProducto.Cargando
            _periodoSeleccionado.value = PeriodoReporte.ANIO

            val resultado = obtenerReporteProductosAnioUseCase()

            _estadoReporte.value = when {
                resultado.isSuccess -> {
                    val reportes = resultado.getOrNull() ?: emptyList()
                    EstadoReporteProducto.Exitoso(reportes)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar reporte del año"
                    EstadoReporteProducto.Error(mensaje)
                }
                else -> EstadoReporteProducto.Error("Estado inesperado")
            }
        }
    }

    /**
     * Carga el reporte de productos PERSONALIZABLE (rango de fechas).
     *
     * @param fechaInicio Fecha de inicio en formato "YYYY-MM-DD"
     * @param fechaFin Fecha de fin en formato "YYYY-MM-DD"
     */
    fun cargarReportePersonalizable(fechaInicio: String, fechaFin: String) {
        viewModelScope.launch {
            _estadoReporte.value = EstadoReporteProducto.Cargando
            _periodoSeleccionado.value = PeriodoReporte.PERSONALIZABLE

            val resultado = obtenerReporteProductosPersonalizableUseCase(fechaInicio, fechaFin)

            _estadoReporte.value = when {
                resultado.isSuccess -> {
                    val reportes = resultado.getOrNull() ?: emptyList()
                    EstadoReporteProducto.Exitoso(reportes)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar reporte personalizable"
                    EstadoReporteProducto.Error(mensaje)
                }
                else -> EstadoReporteProducto.Error("Estado inesperado")
            }
        }
    }

    /**
     * Recarga el reporte según el periodo seleccionado.
     */
    fun recargarReporte() {
        when (_periodoSeleccionado.value) {
            PeriodoReporte.HOY -> cargarReporteHoy()
            PeriodoReporte.AYER -> cargarReporteAyer()
            PeriodoReporte.SEMANA -> cargarReporteSemana()
            PeriodoReporte.MES -> cargarReporteMes()
            PeriodoReporte.ANIO -> cargarReporteAnio()
            PeriodoReporte.PERSONALIZABLE -> {
                // Para personalizable, no podemos recargar sin las fechas
                // La UI debe llamar cargarReportePersonalizable directamente
            }
        }
    }
}

/**
 * Estados del reporte de productos.
 */
sealed class EstadoReporteProducto {
    /**
     * Estado inicial (antes de cargar).
     */
    data object Inicial : EstadoReporteProducto()

    /**
     * Estado de carga (mostrando indicador).
     */
    data object Cargando : EstadoReporteProducto()

    /**
     * Estado exitoso con lista de reportes.
     *
     * @param reportes Lista de reportes de productos
     */
    data class Exitoso(val reportes: List<ReporteProducto>) : EstadoReporteProducto()

    /**
     * Estado de error con mensaje.
     *
     * @param mensaje Mensaje de error a mostrar
     */
    data class Error(val mensaje: String) : EstadoReporteProducto()
}

/**
 * Enum que representa los periodos de reporte disponibles.
 */
enum class PeriodoReporte {
    HOY,
    AYER,
    SEMANA,
    MES,
    ANIO,
    PERSONALIZABLE
}