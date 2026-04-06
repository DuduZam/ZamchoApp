package com.dutech.kioskoauthmanager.presentation.perfil.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dutech.kioskoauthmanager.domain.usecase.Dueno.ObtenerDuenoUseCase

/**
 * Factory para crear el ProfileViewModel con sus dependencias.
 */
class ProfileViewModelFactory(
    private val obtenerDuenoUseCase: ObtenerDuenoUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(obtenerDuenoUseCase) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}