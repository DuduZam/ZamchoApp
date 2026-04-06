package com.dutech.kioskoauthmanager.presentation.Inventario.Producto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dutech.kioskoauthmanager.domain.repository.ImageRepository
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.ActualizarProductoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.CrearProductoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.EliminarProductoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.InterruptorVisibilidadProductoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.ListarProductosUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto.ObtenerProximoIdProductoUseCase

/**
 * Factory para crear instancias de ProductoViewModel.
 *
 * Esta clase implementa el patrón Factory para crear ViewModels con dependencias.
 * Como NO estamos usando Hilt, necesitamos esta factory para inyectar los UseCases
 * manualmente en el ViewModel.
 *
 * Patrón Factory:
 * - Encapsula la lógica de creación de objetos complejos
 * - Permite inyectar dependencias al ViewModel
 * - Es requerido por ViewModelProvider para crear ViewModels personalizados
 *
 * @param listarProductosUseCase Caso de uso para listar productos
 * @param crearProductoUseCase Caso de uso para crear producto
 * @param actualizarProductoUseCase Caso de uso para actualizar producto
 * @param interruptorVisibilidadProductoUseCase Caso de uso para cambiar visibilidad
 * @param eliminarProductoUseCase Caso de uso para eliminar producto
 */
class ProductoViewModelFactory(
    private val listarProductosUseCase: ListarProductosUseCase,
    private val obtenerProximoIdProductoUseCase: ObtenerProximoIdProductoUseCase,
    private val crearProductoUseCase: CrearProductoUseCase,
    private val actualizarProductoUseCase: ActualizarProductoUseCase,
    private val interruptorVisibilidadProductoUseCase: InterruptorVisibilidadProductoUseCase,
    private val eliminarProductoUseCase: EliminarProductoUseCase,
    private val imageRepository: ImageRepository
) : ViewModelProvider.Factory {

    /**
     * Crea una instancia del ViewModel solicitado.
     *
     * Esta función es llamada automáticamente por ViewModelProvider cuando
     * se solicita un ViewModel. Verifica el tipo de ViewModel solicitado
     * y retorna una instancia apropiada con las dependencias inyectadas.
     *
     * @param modelClass La clase del ViewModel a crear
     * @return Una instancia del ViewModel solicitado
     * @throws IllegalArgumentException Si el ViewModel solicitado no es ProductoViewModel
     */
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Verificamos que se esté solicitando ProductoViewModel
        if (modelClass.isAssignableFrom(ProductoViewModel::class.java)) {
            // Creamos y retornamos la instancia con las dependencias inyectadas
            return ProductoViewModel(
                listarProductosUseCase = listarProductosUseCase,
                obtenerProximoIdProductoUseCase = obtenerProximoIdProductoUseCase,
                crearProductoUseCase = crearProductoUseCase,
                actualizarProductoUseCase = actualizarProductoUseCase,
                interruptorVisibilidadProductoUseCase = interruptorVisibilidadProductoUseCase,
                eliminarProductoUseCase = eliminarProductoUseCase,
                imageRepository = imageRepository
            ) as T
        }

        // Si se solicita un ViewModel diferente, lanzamos una excepción
        throw IllegalArgumentException("Clase de ViewModel desconocida: ${modelClass.name}")
    }
}