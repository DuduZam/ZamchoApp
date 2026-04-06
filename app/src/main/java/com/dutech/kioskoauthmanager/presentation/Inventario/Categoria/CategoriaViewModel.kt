package com.dutech.kioskoauthmanager.presentation.Inventario.Categoria

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dutech.kioskoauthmanager.domain.model.Categoria
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.CrearCategoriaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.EliminarCategoriaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.ListarCategoriasUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.ModificarCategoriaUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para las pantallas de Categorías.
 *
 * Este ViewModel maneja todas las operaciones CRUD de categorías:
 * - Listar categorías
 * - Crear nueva categoría
 * - Modificar categoría existente
 * - Eliminar categoría
 *
 * MVVM Pattern: El ViewModel expone estados observables (StateFlow)
 * y funciones para que la UI interactúe con la lógica de negocio.
 *
 * @param listarCategoriasUseCase Caso de uso para listar categorías
 * @param crearCategoriaUseCase Caso de uso para crear categoría
 * @param modificarCategoriaUseCase Caso de uso para modificar categoría
 * @param eliminarCategoriaUseCase Caso de uso para eliminar categoría
 */
class CategoriaViewModel(
    private val listarCategoriasUseCase: ListarCategoriasUseCase,
    private val crearCategoriaUseCase: CrearCategoriaUseCase,
    private val modificarCategoriaUseCase: ModificarCategoriaUseCase,
    private val eliminarCategoriaUseCase: EliminarCategoriaUseCase
) : ViewModel() {

    // ==================== ESTADO DE LISTA ====================

    /**
     * Estado privado mutable de la lista de categorías.
     */
    private val _estadoLista = MutableStateFlow<EstadoLista>(EstadoLista.Inicial)

    /**
     * Estado público inmutable de la lista de categorías.
     */
    val estadoLista: StateFlow<EstadoLista> = _estadoLista.asStateFlow()

    // ==================== ESTADO DE OPERACIÓN (CREAR/MODIFICAR/ELIMINAR) ====================

    /**
     * Estado privado mutable de operaciones (crear, modificar, eliminar).
     */
    private val _estadoOperacion = MutableStateFlow<EstadoOperacion>(EstadoOperacion.Inicial)

    /**
     * Estado público inmutable de operaciones.
     */
    val estadoOperacion: StateFlow<EstadoOperacion> = _estadoOperacion.asStateFlow()

    // ==================== ESTADO DEL CAMPO NOMBRE ====================

    /**
     * Estado privado mutable del campo nombre (usado en crear/modificar).
     */
    private val _nombre = MutableStateFlow("")

    /**
     * Estado público inmutable del campo nombre.
     */
    val nombre: StateFlow<String> = _nombre.asStateFlow()

    // ==================== FUNCIONES DE LISTA ====================

    /**
     * Carga la lista de categorías desde el servidor.
     */
    fun cargarCategorias() {
        viewModelScope.launch {
            _estadoLista.value = EstadoLista.Cargando

            val resultado = listarCategoriasUseCase()

            _estadoLista.value = when {
                resultado.isSuccess -> {
                    val categorias = resultado.getOrNull() ?: emptyList()
                    EstadoLista.Exitoso(categorias)
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al cargar categorías"
                    EstadoLista.Error(mensaje)
                }
                else -> EstadoLista.Error("Estado inesperado")
            }
        }
    }

    /**
     * Recarga la lista de categorías.
     */
    fun recargarCategorias() {
        cargarCategorias()
    }

    // ==================== FUNCIONES DE CAMPO ====================

    /**
     * Actualiza el valor del campo nombre.
     */
    fun actualizarNombre(valor: String) {
        _nombre.value = valor
    }

    /**
     * Limpia el campo nombre.
     */
    fun limpiarNombre() {
        _nombre.value = ""
    }

    // ==================== FUNCIONES DE OPERACIONES ====================

    /**
     * Crea una nueva categoría.
     *
     * @param idDueno ID del dueño que crea la categoría
     */
    fun crearCategoria(idDueno: Int) {
        viewModelScope.launch {
            _estadoOperacion.value = EstadoOperacion.Procesando

            val resultado = crearCategoriaUseCase(
                nombre = _nombre.value,
                idDueno = idDueno
            )

            _estadoOperacion.value = when {
                resultado.isSuccess -> {
                    // Limpiamos el campo después de crear
                    limpiarNombre()
                    // Recargamos la lista
                    cargarCategorias()
                    EstadoOperacion.Exitoso
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al crear categoría"
                    EstadoOperacion.Error(mensaje)
                }
                else -> EstadoOperacion.Error("Estado inesperado")
            }
        }
    }

    /**
     * Modifica una categoría existente.
     *
     * @param idCategoria ID de la categoría a modificar
     * @param idDueno ID del dueño que modifica la categoría
     */
    fun modificarCategoria(idCategoria: Int, idDueno: Int) {
        viewModelScope.launch {
            _estadoOperacion.value = EstadoOperacion.Procesando

            val resultado = modificarCategoriaUseCase(
                nombre = _nombre.value,
                idCategoria = idCategoria,
                idDueno = idDueno
            )

            _estadoOperacion.value = when {
                resultado.isSuccess -> {
                    // Recargamos la lista
                    cargarCategorias()
                    EstadoOperacion.Exitoso
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al modificar categoría"
                    EstadoOperacion.Error(mensaje)
                }
                else -> EstadoOperacion.Error("Estado inesperado")
            }
        }
    }

    /**
     * Elimina una categoría.
     *
     * @param idCategoria ID de la categoría a eliminar
     * @param idDueno ID del dueño que elimina la categoría
     */
    fun eliminarCategoria(idCategoria: Int, idDueno: Int) {
        viewModelScope.launch {
            _estadoOperacion.value = EstadoOperacion.Procesando

            val resultado = eliminarCategoriaUseCase(
                idCategoria = idCategoria,
                idDueno = idDueno
            )

            _estadoOperacion.value = when {
                resultado.isSuccess -> {
                    // Recargamos la lista
                    cargarCategorias()
                    EstadoOperacion.Exitoso
                }
                resultado.isFailure -> {
                    val mensaje = resultado.exceptionOrNull()?.message
                        ?: "Error al eliminar categoría"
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
     * Carga el nombre de una categoría para editarla.
     *
     * @param categoria La categoría a editar
     */
    fun cargarCategoriaParaEditar(categoria: Categoria) {
        _nombre.value = categoria.nombre
    }
}

/**
 * Estados de la lista de categorías.
 */
sealed class EstadoLista {
    data object Inicial : EstadoLista()
    data object Cargando : EstadoLista()
    data class Exitoso(val categorias: List<Categoria>) : EstadoLista()
    data class Error(val mensaje: String) : EstadoLista()
}

/**
 * Estados de operaciones (crear, modificar, eliminar).
 */
sealed class EstadoOperacion {
    data object Inicial : EstadoOperacion()
    data object Procesando : EstadoOperacion()
    data object Exitoso : EstadoOperacion()
    data class Error(val mensaje: String) : EstadoOperacion()
}