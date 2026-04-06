package com.dutech.kioskoauthmanager.presentation.perfil.deleteprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dutech.kioskoauthmanager.domain.usecase.Dueno.EliminarDuenoUseCase

class DeleteProfileViewModelFactory(
    private val eliminarDuenoUseCase: EliminarDuenoUseCase
) : ViewModelProvider.Factory {

    // Suprime la advertencia de 'unchecked cast' al crear el ViewModel
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DeleteProfileViewModel::class.java)) {
            return DeleteProfileViewModel(
                eliminarDuenoUseCase = eliminarDuenoUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}