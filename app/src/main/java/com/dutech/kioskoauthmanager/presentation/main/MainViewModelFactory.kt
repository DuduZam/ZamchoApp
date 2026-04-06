package com.dutech.kioskoauthmanager.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dutech.kioskoauthmanager.domain.usecase.autenticacion.LogoutUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Dueno.ObservarSesionUseCase

/**
 * Factory para crear el MainViewModel con sus dependencias.
 */
class MainViewModelFactory(
    private val observarSesionUseCase: ObservarSesionUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel(observarSesionUseCase, logoutUseCase) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}