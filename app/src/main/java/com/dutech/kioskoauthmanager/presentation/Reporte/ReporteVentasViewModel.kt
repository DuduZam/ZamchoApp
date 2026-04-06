package com.dutech.kioskoauthmanager.presentation.Reporte

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dutech.kioskoauthmanager.domain.model.ReporteVentas
import com.dutech.kioskoauthmanager.domain.usecase.Reporte.Venta.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para los reportes de ventas.
 *
 * Este ViewModel maneja todas las operaciones de reportes de ventas generales:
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
 * @param obtenerReporteVentasHoyUseCase Caso de uso para reporte de hoy
 * @param obtenerReporteVentasAyerUseCase Caso de uso para reporte de ayer
 * @param obtenerReporteVentasSemanaUseCase Caso de uso para reporte de semana
 * @param obtenerReporteVentasMesUseCase Caso de uso para reporte de mes
 * @param obtenerReporteVentasAnioUseCase Caso de uso para reporte de año
 * @param obtenerReporteVentasPersonalizableUseCase Caso de uso para reporte personalizable
 */
class ReporteVentasViewModel(
    private val obtenerReporteVentasHoyUseCase: ObtenerReporteVentasHoyUseCase,
    private val obtenerReporteVentasAyerUseCase: ObtenerReporteVentasAyerUseCase,
    private val obtenerReporteVentasSemanaUseCase: ObtenerReporteVentasSemanaUseCase,
    private val obtenerReporteVentasMesUseCase: ObtenerReporteVentasMesUseCase,
    private val obtenerReporteVentasAnioUseCase: ObtenerReporteVentasAnioUseCase,
    private val obtenerReporteVentasPersonalizableUseCase: ObtenerReporteVentasPersonalizableUseCase
) : ViewModel() {

    // ==================== ESTADO DE REPORTE ====================

    /**
     * Estado privado mutable del reporte de ventas.
     */
    private val _estadoReporte = MutableStateFlow<EstadoReporteVentas>(EstadoReporteVentas.Inicial)

    /**
     * Estado público inmutable del reporte de ventas.
     */
    val estadoReporte: StateFlow<EstadoReporteVentas> = _estadoReporte.asStateFlow()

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
     * Carga el reporte de ventas de HOY.
     */
    fun cargarReporteHoy() {
        viewModelScope.launch {
            _estadoReporte.value = EstadoReporteVentas.Cargando
            _periodoSeleccionado.value = PeriodoReporte.HOY

            val resultado = obtenerReporteVentasHoyUseCase()

            _estadoReporte.value = when {
                resultado.isSuccess -> {
                    val reporte = resultado.getOrNull() ?: ReporteVentas.REPORTE_VACIO
                    EstadoReporteVentas.Exitoso(reporte)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar reporte de hoy"
                    EstadoReporteVentas.Error(mensaje)
                }
                else -> EstadoReporteVentas.Error("Estado inesperado")
            }
        }
    }

    /**
     * Carga el reporte de ventas de AYER.
     */
    fun cargarReporteAyer() {
        viewModelScope.launch {
            _estadoReporte.value = EstadoReporteVentas.Cargando
            _periodoSeleccionado.value = PeriodoReporte.AYER

            val resultado = obtenerReporteVentasAyerUseCase()

            _estadoReporte.value = when {
                resultado.isSuccess -> {
                    val reporte = resultado.getOrNull() ?: ReporteVentas.REPORTE_VACIO
                    EstadoReporteVentas.Exitoso(reporte)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar reporte de ayer"
                    EstadoReporteVentas.Error(mensaje)
                }
                else -> EstadoReporteVentas.Error("Estado inesperado")
            }
        }
    }

    /**
     * Carga el reporte de ventas de la SEMANA.
     */
    fun cargarReporteSemana() {
        viewModelScope.launch {
            _estadoReporte.value = EstadoReporteVentas.Cargando
            _periodoSeleccionado.value = PeriodoReporte.SEMANA

            val resultado = obtenerReporteVentasSemanaUseCase()

            _estadoReporte.value = when {
                resultado.isSuccess -> {
                    val reporte = resultado.getOrNull() ?: ReporteVentas.REPORTE_VACIO
                    EstadoReporteVentas.Exitoso(reporte)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar reporte de la semana"
                    EstadoReporteVentas.Error(mensaje)
                }
                else -> EstadoReporteVentas.Error("Estado inesperado")
            }
        }
    }

    /**
     * Carga el reporte de ventas del MES.
     */
    fun cargarReporteMes() {
        viewModelScope.launch {
            _estadoReporte.value = EstadoReporteVentas.Cargando
            _periodoSeleccionado.value = PeriodoReporte.MES

            val resultado = obtenerReporteVentasMesUseCase()

            _estadoReporte.value = when {
                resultado.isSuccess -> {
                    val reporte = resultado.getOrNull() ?: ReporteVentas.REPORTE_VACIO
                    EstadoReporteVentas.Exitoso(reporte)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar reporte del mes"
                    EstadoReporteVentas.Error(mensaje)
                }
                else -> EstadoReporteVentas.Error("Estado inesperado")
            }
        }
    }

    /**
     * Carga el reporte de ventas del AÑO.
     */
    fun cargarReporteAnio() {
        viewModelScope.launch {
            _estadoReporte.value = EstadoReporteVentas.Cargando
            _periodoSeleccionado.value = PeriodoReporte.ANIO

            val resultado = obtenerReporteVentasAnioUseCase()

            _estadoReporte.value = when {
                resultado.isSuccess -> {
                    val reporte = resultado.getOrNull() ?: ReporteVentas.REPORTE_VACIO
                    EstadoReporteVentas.Exitoso(reporte)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar reporte del año"
                    EstadoReporteVentas.Error(mensaje)
                }
                else -> EstadoReporteVentas.Error("Estado inesperado")
            }
        }
    }

    /**
     * Carga el reporte de ventas PERSONALIZABLE (rango de fechas).
     *
     * @param fechaInicio Fecha de inicio en formato "YYYY-MM-DD"
     * @param fechaFin Fecha de fin en formato "YYYY-MM-DD"
     */
    fun cargarReportePersonalizable(fechaInicio: String, fechaFin: String) {
        viewModelScope.launch {
            _estadoReporte.value = EstadoReporteVentas.Cargando
            _periodoSeleccionado.value = PeriodoReporte.PERSONALIZABLE

            val resultado = obtenerReporteVentasPersonalizableUseCase(fechaInicio, fechaFin)

            _estadoReporte.value = when {
                resultado.isSuccess -> {
                    val reporte = resultado.getOrNull() ?: ReporteVentas.REPORTE_VACIO
                    EstadoReporteVentas.Exitoso(reporte)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar reporte personalizable"
                    EstadoReporteVentas.Error(mensaje)
                }
                else -> EstadoReporteVentas.Error("Estado inesperado")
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
 * Estados del reporte de ventas.
 */
sealed class EstadoReporteVentas {
    /**
     * Estado inicial (antes de cargar).
     */
    data object Inicial : EstadoReporteVentas()

    /**
     * Estado de carga (mostrando indicador).
     */
    data object Cargando : EstadoReporteVentas()

    /**
     * Estado exitoso con el reporte de ventas.
     *
     * @param reporte Reporte de ventas con todas las métricas
     */
    data class Exitoso(val reporte: ReporteVentas) : EstadoReporteVentas()

    /**
     * Estado de error con mensaje.
     *
     * @param mensaje Mensaje de error a mostrar
     */
    data class Error(val mensaje: String) : EstadoReporteVentas()
}