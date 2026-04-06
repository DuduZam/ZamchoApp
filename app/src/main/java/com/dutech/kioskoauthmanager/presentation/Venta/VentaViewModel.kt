package com.dutech.kioskoauthmanager.presentation.Venta

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dutech.kioskoauthmanager.domain.model.DetalleVenta
import com.dutech.kioskoauthmanager.domain.model.DetalleVentaInput
import com.dutech.kioskoauthmanager.domain.model.Venta
import com.dutech.kioskoauthmanager.domain.usecase.Venta.ActualizarEstadoVentaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Venta.ListarVentasDiaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Venta.ObtenerDetallesVentaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Venta.RegistrarVentaUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ViewModel para las pantallas de Ventas.
 *
 * Este ViewModel maneja todas las operaciones de ventas:
 * - Registrar nueva venta
 * - Actualizar estado de venta
 * - Listar ventas del día
 * - Ver detalles de venta
 *
 * MVVM Pattern: El ViewModel expone estados observables (StateFlow)
 * y funciones para que la UI interactúe con la lógica de negocio.
 *
 * @param registrarVentaUseCase Caso de uso para registrar venta
 * @param actualizarEstadoVentaUseCase Caso de uso para actualizar estado
 * @param listarVentasDiaUseCase Caso de uso para listar ventas del día
 * @param obtenerDetallesVentaUseCase Caso de uso para obtener detalles
 */
class VentaViewModel(
    private val registrarVentaUseCase: RegistrarVentaUseCase,
    private val actualizarEstadoVentaUseCase: ActualizarEstadoVentaUseCase,
    private val listarVentasDiaUseCase: ListarVentasDiaUseCase,
    private val obtenerDetallesVentaUseCase: ObtenerDetallesVentaUseCase
) : ViewModel() {

    // ==================== ESTADO DE LISTA DE VENTAS ====================

    /**
     * Estado privado mutable de la lista de ventas.
     */
    private val _estadoLista = MutableStateFlow<EstadoLista>(EstadoLista.Inicial)

    /**
     * Estado público inmutable de la lista de ventas.
     */
    val estadoLista: StateFlow<EstadoLista> = _estadoLista.asStateFlow()

    // ==================== ESTADO DE OPERACIÓN ====================

    /**
     * Estado privado mutable de operaciones (registrar, actualizar estado).
     */
    private val _estadoOperacion = MutableStateFlow<EstadoOperacion>(EstadoOperacion.Inicial)

    /**
     * Estado público inmutable de operaciones.
     */
    val estadoOperacion: StateFlow<EstadoOperacion> = _estadoOperacion.asStateFlow()

    // ==================== ESTADO DE DETALLES DE VENTA ====================

    /**
     * Estado privado mutable de los detalles de una venta.
     */
    private val _estadoDetalles = MutableStateFlow<EstadoDetalles>(EstadoDetalles.Inicial)

    /**
     * Estado público inmutable de los detalles.
     */
    val estadoDetalles: StateFlow<EstadoDetalles> = _estadoDetalles.asStateFlow()

    // ==================== CARRITO DE COMPRA (PARA REGISTRAR VENTA) ====================

    /**
     * Lista de productos en el carrito para registrar una nueva venta.
     */
    private val _carrito = MutableStateFlow<List<ItemCarrito>>(emptyList())

    /**
     * Estado público del carrito.
     */
    val carrito: StateFlow<List<ItemCarrito>> = _carrito.asStateFlow()

    /**
     * Forma de pago seleccionada (false = Efectivo, true = QR).
     */
    private val _formaPago = MutableStateFlow(false)

    /**
     * Estado público de la forma de pago.
     */
    val formaPago: StateFlow<Boolean> = _formaPago.asStateFlow()

    // ==================== FECHA SELECCIONADA ====================

    /**
     * Fecha seleccionada para filtrar ventas.
     */
    private val _fechaSeleccionada = MutableStateFlow(
        SimpleDateFormat("yyyy-MM-dd", Locale("es","ES")).format(Date())
    )

    /**
     * Estado público de la fecha seleccionada.
     */
    val fechaSeleccionada: StateFlow<String> = _fechaSeleccionada.asStateFlow()

    /**
     * Convierte una fecha en formato ISO ("yyyy-MM-dd") a un formato legible en español.
     *
     * Compatible con API 24 usando SimpleDateFormat.
     *
     * Ejemplo de entrada: "2026-01-07"
     * Ejemplo de salida:  "07 de enero de 2026"
     *
     * @param fechaISO Fecha en formato "yyyy-MM-dd".
     * @return Cadena en formato "dd de MMMM de yyyy", o null si la fecha no es válida.
     */
    fun convertirFechaLegibleLegacy(fechaISO: String?): String? {
        return try {
            fechaISO?.let {
                val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US) // formato de entrada
                val date: Date? = parser.parse(it)

                val formatter = SimpleDateFormat("dd 'de' MMMM 'de' yyyy", Locale("es", "ES"))
                date?.let { d -> formatter.format(d) }
            }
        } catch (e: Exception) {
            null // Manejo seguro en caso de error de parseo
        }
    }

    // Valor ya formateado, no reactivo
    val fechaSeleccionadaLegible: String get() = convertirFechaLegibleLegacy(_fechaSeleccionada.value) ?: ""




    // ==================== FUNCIONES DE LISTA ====================

    /**
     * Carga las ventas de un día específico.
     */
    fun cargarVentasDia(fecha: String) {
        viewModelScope.launch {
            _estadoLista.value = EstadoLista.Cargando

            val resultado = listarVentasDiaUseCase(fecha)

            _estadoLista.value = when {
                resultado.isSuccess -> {
                    val ventas = resultado.getOrNull() ?: emptyList()
                    EstadoLista.Exitoso(ventas)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar ventas"
                    EstadoLista.Error(mensaje)
                }
                else -> EstadoLista.Error("Estado inesperado")
            }
        }
    }

    /**
     * Carga las ventas del día actual.
     */
    fun cargarVentasHoy() {
        val hoy = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
        _fechaSeleccionada.value = hoy
        cargarVentasDia(hoy)
    }

    /**
     * Recarga las ventas.
     */
    fun recargarVentas() {
        cargarVentasDia(_fechaSeleccionada.value)
    }

    /**
     * Actualiza la fecha seleccionada y carga las ventas.
     */
    fun actualizarFechaSeleccionada(fecha: String) {
        _fechaSeleccionada.value = fecha
        cargarVentasDia(fecha)
    }

    // ==================== FUNCIONES DE CARRITO ====================

    /**
     * Agrega un producto al carrito.
     */
    fun agregarProductoAlCarrito(idProducto: Int, nombreProducto: String, precio: Float) {

        // Obtener carrito actual
        val carritoActual = _carrito.value.toMutableList()

        // Verificar si el producto ya está en el carrito
        val index = carritoActual.indexOfFirst { it.idProducto == idProducto }

        if (index >= 0) {
            // Si ya existe, incrementar cantidad
            carritoActual[index] = carritoActual[index].copy(
                cantidad = carritoActual[index].cantidad + 1
            )
        } else {
            // Si no existe, agregar nuevo
            carritoActual.add(
                ItemCarrito(
                    idProducto = idProducto,
                    nombreProducto = nombreProducto,
                    precio = precio,
                    cantidad = 1
                )
            )
        }

        _carrito.value = carritoActual
    }

    /**
     * Actualiza la cantidad de un producto en el carrito.
     */
    fun actualizarCantidadProducto(idProducto: Int, nuevaCantidad: Int) {
        val carritoActual = _carrito.value.toMutableList()
        val index = carritoActual.indexOfFirst { it.idProducto == idProducto }

        if (index >= 0) {
            if (nuevaCantidad > 0) {
                // Actualizar cantidad
                carritoActual[index] = carritoActual[index].copy(cantidad = nuevaCantidad)
            } else {
                // Eliminar producto
                carritoActual.removeAt(index)
            }
            _carrito.value = carritoActual
        }
    }

    /**
     * Elimina un producto del carrito.
     */
    fun eliminarProductoDelCarrito(idProducto: Int) {
        // Eliminar producto
        _carrito.value = _carrito.value.filter { it.idProducto != idProducto }
    }

    /**
     * Limpia tod0 el carrito.
     */
    fun limpiarCarrito() {
        _carrito.value = emptyList()
    }

    /**
     * Calcula el total del carrito.
     */
    fun calcularTotalCarrito(): Float {
        return _carrito.value.sumOf { (it.precio * it.cantidad).toDouble() }.toFloat()
    }

    /**
     * Actualiza la forma de pago.
     */
    fun actualizarFormaPago(esEfectivo: Boolean) {
        _formaPago.value = esEfectivo
    }

    // ==================== FUNCIONES DE OPERACIONES ====================

    /**
     * Registra una nueva venta.
     */
    fun registrarVenta(idDueno: Int) {
        viewModelScope.launch {
            _estadoOperacion.value = EstadoOperacion.Procesando

            // Convertir el carrito a DetalleVentaInput
            val productos = _carrito.value.map { item ->
                DetalleVentaInput(
                    idProducto = item.idProducto,
                    cantidad = item.cantidad
                )
            }

            val resultado = registrarVentaUseCase(
                idDueno = idDueno,
                formaPago = _formaPago.value,
                productos = productos
            )

            _estadoOperacion.value = when {
                resultado.isSuccess -> {
                    // Limpiar carrito después de registrar
                    limpiarCarrito()
                    // Recargar ventas
                    recargarVentas()
                    EstadoOperacion.Exitoso
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al registrar venta"
                    EstadoOperacion.Error(mensaje)
                }
                else -> EstadoOperacion.Error("Estado inesperado")
            }
        }
    }

    /**
     * Actualiza el estado de una venta.
     */
    fun actualizarEstadoVenta(
        idVenta: Int,
        nuevoEstado: Int,
        idDueno: Int? = null,
        razonCancelado: String? = null
    ) {
        viewModelScope.launch {
            _estadoOperacion.value = EstadoOperacion.Procesando

            val resultado = actualizarEstadoVentaUseCase(
                idVenta = idVenta,
                nuevoEstado = nuevoEstado,
                idDueno = idDueno,
                razonCancelado = razonCancelado
            )

            _estadoOperacion.value = when {
                resultado.isSuccess -> {
                    // Recargar ventas
                    recargarVentas()
                    EstadoOperacion.Exitoso
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al actualizar estado"
                    EstadoOperacion.Error(mensaje)
                }
                else -> EstadoOperacion.Error("Estado inesperado")
            }
        }
    }

    /**
     * Resetea el estado de operación.
     */
    fun resetearEstadoOperacion() {
        _estadoOperacion.value = EstadoOperacion.Inicial
    }

    // ==================== FUNCIONES DE DETALLES ====================

    /**
     * Carga los detalles de una venta.
     */
    fun cargarDetallesVenta(idVenta: Int) {
        viewModelScope.launch {
            _estadoDetalles.value = EstadoDetalles.Cargando

            val resultado = obtenerDetallesVentaUseCase(idVenta)

            _estadoDetalles.value = when {
                resultado.isSuccess -> {
                    val detalles = resultado.getOrNull() ?: emptyList()
                    EstadoDetalles.Exitoso(detalles)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar detalles"
                    EstadoDetalles.Error(mensaje)
                }
                else -> EstadoDetalles.Error("Estado inesperado")
            }
        }
    }
}

/**
 * Estados de la lista de ventas.
 */
sealed class EstadoLista {
    data object Inicial : EstadoLista()
    data object Cargando : EstadoLista()
    data class Exitoso(val ventas: List<Venta>) : EstadoLista()
    data class Error(val mensaje: String) : EstadoLista()
}

/**
 * Estados de operaciones (registrar, actualizar estado).
 */
sealed class EstadoOperacion {
    data object Inicial : EstadoOperacion()
    data object Procesando : EstadoOperacion()
    data object Exitoso : EstadoOperacion()
    data class Error(val mensaje: String) : EstadoOperacion()
}

/**
 * Estados de los detalles de una venta.
 */
sealed class EstadoDetalles {
    data object Inicial : EstadoDetalles()
    data object Cargando : EstadoDetalles()
    data class Exitoso(val detalles: List<DetalleVenta>) : EstadoDetalles()
    data class Error(val mensaje: String) : EstadoDetalles()
}

/**
 * Data class para representar un item en el carrito.
 */
data class ItemCarrito(
    val idProducto: Int,
    val nombreProducto: String,
    val precio: Float,
    val cantidad: Int
) {
    fun subtotal(): Float = precio * cantidad
    fun subtotalFormateado(): String = String.format("%.2f", subtotal())
}