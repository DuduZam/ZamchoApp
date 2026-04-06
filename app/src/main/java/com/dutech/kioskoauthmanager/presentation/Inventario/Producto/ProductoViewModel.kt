package com.dutech.kioskoauthmanager.presentation.Inventario.Producto

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dutech.kioskoauthmanager.core.utils.uriToWebpFile
import com.dutech.kioskoauthmanager.data.remote.config.NetworkConfig
import com.dutech.kioskoauthmanager.domain.model.Producto
import com.dutech.kioskoauthmanager.domain.repository.ImageRepository
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.ActualizarProductoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.CrearProductoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.EliminarProductoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.InterruptorVisibilidadProductoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.ListarProductosUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.ObtenerProximoIdProductoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para las pantallas de Productos.
 *
 * Este ViewModel maneja todas las operaciones CRUD de productos:
 * - Listar productos visibles
 * - Crear nuevo producto
 * - Actualizar producto existente
 * - Cambiar visibilidad de producto
 * - Eliminar producto
 *
 * MVVM Pattern: El ViewModel expone estados observables (StateFlow)
 * y funciones para que la UI interactúe con la lógica de negocio.
 *
 * @param listarProductosUseCase Caso de uso para listar productos
 * @param crearProductoUseCase Caso de uso para crear producto
 * @param actualizarProductoUseCase Caso de uso para actualizar producto
 * @param interruptorVisibilidadProductoUseCase Caso de uso para cambiar visibilidad
 * @param eliminarProductoUseCase Caso de uso para eliminar producto
 */
class ProductoViewModel(
    private val listarProductosUseCase: ListarProductosUseCase,
    private val obtenerProximoIdProductoUseCase: ObtenerProximoIdProductoUseCase,
    private val crearProductoUseCase: CrearProductoUseCase,
    private val actualizarProductoUseCase: ActualizarProductoUseCase,
    private val interruptorVisibilidadProductoUseCase: InterruptorVisibilidadProductoUseCase,
    private val eliminarProductoUseCase: EliminarProductoUseCase,
    private val imageRepository: ImageRepository
) : ViewModel() {

    // ==================== ESTADO DE LISTA ====================

    /**
     * Estado privado mutable de la lista de productos.
     */
    private val _estadoLista = MutableStateFlow<EstadoLista>(EstadoLista.Inicial)

    /**
     * Estado público inmutable de la lista de productos.
     */
    val estadoLista: StateFlow<EstadoLista> = _estadoLista.asStateFlow()

    // ==================== ESTADO DE OPERACIÓN (CREAR/ACTUALIZAR/ELIMINAR) ====================

    /**
     * Estado privado mutable de operaciones (crear, actualizar, eliminar, visibilidad).
     */
    private val _estadoOperacion = MutableStateFlow<EstadoOperacion>(EstadoOperacion.Inicial)

    /**
     * Estado público inmutable de operaciones.
     */
    val estadoOperacion: StateFlow<EstadoOperacion> = _estadoOperacion.asStateFlow()

    // ==================== CAMPOS DEL FORMULARIO ====================

    /**
     * Estado privado mutable del campo nombre.
     */
    private val _nombre = MutableStateFlow("")

    /**
     * Estado público inmutable del campo nombre.
     */
    val nombre: StateFlow<String> = _nombre.asStateFlow()

    /**
     * Estado privado mutable del campo precio.
     */
    private val _precio = MutableStateFlow("")

    /**
     * Estado público inmutable del campo precio.
     */
    val precio: StateFlow<String> = _precio.asStateFlow()

    // Guardamos la foto original para saber si realmente se borró
    private var fotoUrlOriginal: String? = null

    // ==================== SELECCIÓN DE IMAGEN ====================
    private val _fotoUriSeleccionada = MutableStateFlow<Uri?>(null)
    val fotoUriSeleccionada: StateFlow<Uri?> = _fotoUriSeleccionada.asStateFlow()

    fun seleccionarFoto(uri: Uri?) {
        _fotoUriSeleccionada.value = uri
    }

    fun limpiarFoto() {
        _fotoUriSeleccionada.value = null
    }

    fun actualizarFotoUrl(valor: String) {
        _fotoUrl.value = valor
    }

    /**
     * Estado privado mutable del campo fotoUrl.
     */
    private val _fotoUrl = MutableStateFlow("")

    /**
     * Estado público inmutable del campo fotoUrl.
     */
    val fotoUrl: StateFlow<String> = _fotoUrl.asStateFlow()

    /**
     * Estado privado mutable del ID de categoría seleccionada.
     */
    private val _idCategoriaSeleccionada = MutableStateFlow<Int?>(null)

    /**
     * Estado público inmutable del ID de categoría seleccionada.
     */
    val idCategoriaSeleccionada: StateFlow<Int?> = _idCategoriaSeleccionada.asStateFlow()

    // ==================== FUNCIONES DE LISTA ====================

    /**
     * Carga la lista de productos visibles desde el servidor.
     */
    fun cargarProductos() {
        viewModelScope.launch {
            _estadoLista.value = EstadoLista.Cargando

            val resultado = listarProductosUseCase()

            _estadoLista.value = when {
                resultado.isSuccess -> {
                    val productos = resultado.getOrNull() ?: emptyList()
                    EstadoLista.Exitoso(productos)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar productos"
                    EstadoLista.Error(mensaje)
                }
                else -> EstadoLista.Error("Estado inesperado")
            }
        }
    }

    /**
     * Recarga la lista de productos.
     */
    fun recargarProductos() {
        cargarProductos()
    }

    // ==================== FUNCIONES DE CAMPOS ====================

    /**
     * Actualiza el valor del campo nombre.
     */
    fun actualizarNombre(valor: String) {
        _nombre.value = valor
    }

    /**
     * Actualiza el valor del campo precio.
     */
    fun actualizarPrecio(valor: String) {
        _precio.value = valor
    }

    /**
     * Actualiza el ID de la categoría seleccionada.
     */
    fun actualizarCategoriaSeleccionada(idCategoria: Int?) {
        _idCategoriaSeleccionada.value = idCategoria
    }

    /**
     * Limpia todos los campos del formulario.
     */
    fun limpiarCampos() {
        _nombre.value = ""
        _precio.value = ""
        _fotoUrl.value = ""
        limpiarFoto()
        _idCategoriaSeleccionada.value = null
    }

    // ==================== FUNCIONES DE OPERACIONES ====================

    /**
     * Crea un nuevo producto.
     *
     * @param context Contexto de la aplicación
     * @param idDueno ID del dueño que crea el producto
     */
    fun crearProducto(context: Context, idDueno: Int) {
        viewModelScope.launch {
            _estadoOperacion.value = EstadoOperacion.Procesando

            // Convertimos el precio de String a Float
            val precioFloat = _precio.value.toFloatOrNull()

            if (precioFloat == null) {
                _estadoOperacion.value = EstadoOperacion.Error("El precio debe ser un número válido")
                return@launch
            }

            val idCategoria = _idCategoriaSeleccionada.value

            if (idCategoria == null) {
                _estadoOperacion.value = EstadoOperacion.Error("Debe seleccionar una categoría")
                return@launch
            }

            val proximoIdProductoResultado = obtenerProximoIdProductoUseCase()
            val proximoIdProducto: Int? = proximoIdProductoResultado.getOrNull()


            // -------------------------------------------------------------
            //                 PROCESO DE SUBIDA DE IMAGEN
            // -------------------------------------------------------------

            // Si el usuario seleccionó una imagen...
            val uriSeleccionada = _fotoUriSeleccionada.value

            var fotoUrlParaEnviar: String? = _fotoUrl.value.ifBlank { null }

            // Si el usuario seleccionó una imagen NUEVA de la galería...
            if (uriSeleccionada != null) {
                // A. Convertir Uri -> Archivo WebP (usando tu utilidad)
                val archivoWebP = uriToWebpFile(context, uriSeleccionada)

                if (archivoWebP != null && proximoIdProducto != null) {
                    // B. Subir a FastAPI
                    val resultadoSubida = imageRepository.uploadProductImage(
                        idProducto = proximoIdProducto,
                        imageFile = archivoWebP
                    )

                    if (resultadoSubida.isSuccess) {
                        // C. ¡Éxito! Obtenemos la URL nueva del servidor
                        // Ejemplo: "/imagenes/perfil/Dueno1_2025.webp"
                        val urlServidor = resultadoSubida.getOrNull()
                        if (!urlServidor.isNullOrEmpty()) {
                            // AQUÍ: Construyes la URL completa de una vez
                            fotoUrlParaEnviar = NetworkConfig.DIR_IMG + "/api$urlServidor"
                        }
                    } else {
                        // D. Falló la subida (Internet, servidor caído, etc.)
                        val errorReal = resultadoSubida.exceptionOrNull()
                        println("🚨 ERROR FATAL SUBIENDO FOTO: ${errorReal?.message}") // <--- Agrega esto
                        errorReal?.printStackTrace() // <--- Y esto para ver detalles en el Logcat

                        _estadoOperacion.value = EstadoOperacion.Error("Error al subir la imagen. Intenta de nuevo.")
                        return@launch
                    }

                    // Opcional: Borrar el archivo temporal para limpiar caché
                    archivoWebP.delete()
                } else {
                    _estadoOperacion.value = EstadoOperacion.Error("Error al procesar la imagen seleccionada.")
                    return@launch
                }
            }

            val fotoUrlCambio = if (uriSeleccionada != null) fotoUrlParaEnviar else null

            val resultado = crearProductoUseCase(
                nombre = _nombre.value,
                precio = precioFloat,
                idCategoria = idCategoria,
                idDueno = idDueno,
                fotoUrl = fotoUrlCambio
            )

            _estadoOperacion.value = when {
                resultado.isSuccess -> {
                    // Limpiamos los campos después de crear
                    limpiarCampos()
                    // Recargamos la lista
                    cargarProductos()
                    EstadoOperacion.Exitoso
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al crear producto"
                    EstadoOperacion.Error(mensaje)
                }
                else -> EstadoOperacion.Error("Estado inesperado")
            }
        }
    }

    /**
     * Actualiza un producto existente.
     *
     * @param idProducto ID del producto a actualizar
     * @param idDueno ID del dueño que actualiza el producto
     */
    fun actualizarProducto(context: Context, idProducto: Int, idDueno: Int) {
        viewModelScope.launch {
            _estadoOperacion.value = EstadoOperacion.Procesando

            // Convertimos el precio de String a Float si no está vacío
            val precioFloat = if (_precio.value.isNotBlank()) {
                _precio.value.toFloatOrNull()
            } else {
                null
            }

            if (_precio.value.isNotBlank() && precioFloat == null) {
                _estadoOperacion.value = EstadoOperacion.Error("El precio debe ser un número válido")
                return@launch
            }

            // -------------------------------------------------------------
            //                 PROCESO DE SUBIDA DE IMAGEN
            // -------------------------------------------------------------

            // Si el usuario seleccionó una imagen...
            val uriSeleccionada = _fotoUriSeleccionada.value

            var fotoUrlParaEnviar: String? = _fotoUrl.value.ifBlank { null }
            var seEligioNuevaFoto = false // <-- Flag local

            // Si el usuario seleccionó una imagen NUEVA de la galería...
            if (uriSeleccionada != null) {
                // A. Convertir Uri -> Archivo WebP (usando tu utilidad)
                val archivoWebP = uriToWebpFile(context, uriSeleccionada)

                if (archivoWebP != null) {
                    // B. Subir a FastAPI
                    val resultadoSubida = imageRepository.uploadProductImage(
                        idProducto = idProducto,
                        imageFile = archivoWebP
                    )

                    if (resultadoSubida.isSuccess) {
                        // C. ¡Éxito! Obtenemos la URL nueva del servidor
                        // Ejemplo: "/imagenes/perfil/Dueno1_2025.webp"
                        val urlServidor = resultadoSubida.getOrNull()
                        if (!urlServidor.isNullOrEmpty()) {
                            // AQUÍ: Construyes la URL completa de una vez
                            fotoUrlParaEnviar = NetworkConfig.DIR_IMG + "/api$urlServidor"
                            seEligioNuevaFoto = true
                        }
                    } else {
                        // D. Falló la subida (Internet, servidor caído, etc.)
                        val errorReal = resultadoSubida.exceptionOrNull()
                        println("🚨 ERROR FATAL SUBIENDO FOTO: ${errorReal?.message}") // <--- Agrega esto
                        errorReal?.printStackTrace() // <--- Y esto para ver detalles en el Logcat

                        _estadoOperacion.value = EstadoOperacion.Error("Error al subir la imagen. Intenta de nuevo.")
                        return@launch
                    }

                    // Opcional: Borrar el archivo temporal para limpiar caché
                    archivoWebP.delete()
                } else {
                    _estadoOperacion.value = EstadoOperacion.Error("Error al procesar la imagen seleccionada.")
                    return@launch
                }
            }

            // 1. Validar si el usuario borró la foto de la UI y originalmente SÍ había una foto
            val seEliminoFoto = !fotoUrlOriginal.isNullOrEmpty() &&
                    _fotoUrl.value.isEmpty() &&
                    uriSeleccionada == null

            val fotoUrlCambio: String? = when {
                uriSeleccionada != null -> fotoUrlParaEnviar
                seEliminoFoto -> "NULO"
                else -> null
            }

            // Dentro de actualizarProducto
            println("DEBUG ACTUALIZAR:")
            println("idProducto: $idProducto")
            println("idCategoria: ${_idCategoriaSeleccionada.value}")
            println("seEligioNuevaFoto: $seEligioNuevaFoto")

            val resultado = actualizarProductoUseCase(
                idProducto = idProducto,
                idDueno = idDueno,
                nombre = _nombre.value.ifBlank { null },
                precio = precioFloat,
                fotoUrl = fotoUrlCambio,
                idCategoria = _idCategoriaSeleccionada.value,
                seEligioNuevaFoto = seEligioNuevaFoto,
                seEliminoFoto = seEliminoFoto // <-- AÑADIR ESTO
            )

            _estadoOperacion.value = when {
                resultado.isSuccess -> {
                    // Recargamos la lista
                    cargarProductos()
                    EstadoOperacion.Exitoso
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al actualizar producto"
                    EstadoOperacion.Error(mensaje)
                }
                else -> EstadoOperacion.Error("Estado inesperado")
            }
        }
    }

    /**
     * Cambia la visibilidad de un producto.
     *
     * @param idProducto ID del producto
     * @param idDueno ID del dueño que cambia la visibilidad
     */
    fun cambiarVisibilidadProducto(idProducto: Int, idDueno: Int) {
        viewModelScope.launch {
            _estadoOperacion.value = EstadoOperacion.Procesando

            val resultado = interruptorVisibilidadProductoUseCase(
                idProducto = idProducto,
                idDueno = idDueno
            )

            _estadoOperacion.value = when {
                resultado.isSuccess -> {
                    // Recargamos la lista
                    cargarProductos()
                    EstadoOperacion.Exitoso
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cambiar visibilidad"
                    EstadoOperacion.Error(mensaje)
                }
                else -> EstadoOperacion.Error("Estado inesperado")
            }
        }
    }

    /**
     * Elimina un producto.
     *
     * @param idProducto ID del producto a eliminar
     * @param idDueno ID del dueño que elimina el producto
     */
    fun eliminarProducto(idProducto: Int, idDueno: Int) {
        viewModelScope.launch {
            _estadoOperacion.value = EstadoOperacion.Procesando

            val resultado = eliminarProductoUseCase(
                idProducto = idProducto,
                idDueno = idDueno
            )

            _estadoOperacion.value = when {
                resultado.isSuccess -> {
                    // Recargamos la lista
                    cargarProductos()
                    EstadoOperacion.Exitoso
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al eliminar producto"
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

    /**
     * Carga los datos de un producto para editarlo.
     *
     * @param producto El producto a editar
     */
    fun cargarProductoParaEditar(producto: Producto) {
        _nombre.value = producto.nombre
        _precio.value = producto.precio.toString()
        _fotoUrl.value = producto.fotoUrl ?: ""
        _idCategoriaSeleccionada.value = producto.idCategoria
        fotoUrlOriginal = producto.fotoUrl // <-- AÑADIR ESTO
    }
}

/**
 * Estados de la lista de productos.
 */
sealed class EstadoLista {
    data object Inicial : EstadoLista()
    data object Cargando : EstadoLista()
    data class Exitoso(val productos: List<Producto>) : EstadoLista()
    data class Error(val mensaje: String) : EstadoLista()
}

/**
 * Estados de operaciones (crear, actualizar, eliminar, visibilidad).
 */
sealed class EstadoOperacion {
    data object Inicial : EstadoOperacion()
    data object Procesando : EstadoOperacion()
    data object Exitoso : EstadoOperacion()
    data class Error(val mensaje: String) : EstadoOperacion()
}