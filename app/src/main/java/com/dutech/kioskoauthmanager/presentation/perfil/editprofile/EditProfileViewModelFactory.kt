package com.dutech.kioskoauthmanager.presentation.perfil.editprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dutech.kioskoauthmanager.domain.repository.ImageRepository
import com.dutech.kioskoauthmanager.domain.usecase.Dueno.ActualizarDuenoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Dueno.ObtenerDuenoUseCase

/**
 * Factory para crear el EditProfileViewModel con sus dependencias.
 */
class EditProfileViewModelFactory(
    private val obtenerDuenoUseCase: ObtenerDuenoUseCase,
    private val actualizarDuenoUseCase: ActualizarDuenoUseCase,
    private val imageRepository: ImageRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EditProfileViewModel::class.java)) {
            return EditProfileViewModel(obtenerDuenoUseCase, actualizarDuenoUseCase, imageRepository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}