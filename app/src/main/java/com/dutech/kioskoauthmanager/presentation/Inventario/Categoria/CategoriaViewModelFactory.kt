package com.dutech.kioskoauthmanager.presentation.Inventario.Categoria

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.CrearCategoriaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.EliminarCategoriaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.ListarCategoriasUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.ModificarCategoriaUseCase

/**
 * Factory para crear instancias de CategoriaViewModel.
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
 * @param listarCategoriasUseCase Caso de uso para listar categorias
 * @param crearCategoriaUseCase Caso de uso para crear categorias
 * @param modificarCategoriaUseCase Caso de uso para actualizar categorias
 * @param eliminarCategoriaUseCase Caso de uso para eliminar categorias
 */
class CategoriaViewModelFactory(
    private val listarCategoriasUseCase: ListarCategoriasUseCase,
    private val crearCategoriaUseCase: CrearCategoriaUseCase,
    private val modificarCategoriaUseCase: ModificarCategoriaUseCase,
    private val eliminarCategoriaUseCase: EliminarCategoriaUseCase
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
        if (modelClass.isAssignableFrom(CategoriaViewModel::class.java)) {
            // Creamos y retornamos la instancia con las dependencias inyectadas
            return CategoriaViewModel(
                listarCategoriasUseCase = listarCategoriasUseCase,
                crearCategoriaUseCase = crearCategoriaUseCase,
                modificarCategoriaUseCase = modificarCategoriaUseCase,
                eliminarCategoriaUseCase = eliminarCategoriaUseCase
            ) as T
        }

        // Si se solicita un ViewModel diferente, lanzamos una excepción
        throw IllegalArgumentException("Clase de ViewModel desconocida: ${modelClass.name}")
    }
}