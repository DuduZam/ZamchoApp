package com.dutech.kioskoauthmanager.presentation.Auditoria

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dutech.kioskoauthmanager.domain.usecase.Auditoria.ObtenerAccionesDuenoUseCase

/**
 * Factory para crear instancias de AuditoriaViewModel.
 *
 * Esta factory es necesaria porque el ViewModel tiene dependencias (UseCases)
 * que deben ser inyectadas en el constructor.
 *
 * Patrón Factory: Permite crear objetos sin exponer la lógica de creación.
 * La factory se encarga de inyectar todas las dependencias necesarias.
 *
 * @param obtenerAccionesDuenoUseCase UseCase para obtener acciones de auditoría
 */
class AuditoriaViewModelFactory(
    private val obtenerAccionesDuenoUseCase: ObtenerAccionesDuenoUseCase
) : ViewModelProvider.Factory {

    /**
     * Crea una nueva instancia del ViewModel solicitado.
     *
     * @param modelClass Clase del ViewModel a crear
     * @return Instancia del ViewModel con todas sus dependencias inyectadas
     * @throws IllegalArgumentException si se solicita un ViewModel desconocido
     */
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Verificamos que se está pidiendo crear un AuditoriaViewModel
        if (modelClass.isAssignableFrom(AuditoriaViewModel::class.java)) {
            // Creamos el ViewModel inyectando el UseCase
            return AuditoriaViewModel(
                obtenerAccionesDuenoUseCase = obtenerAccionesDuenoUseCase
            ) as T
        }

        // Si se pide otro ViewModel, lanzamos excepción
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}