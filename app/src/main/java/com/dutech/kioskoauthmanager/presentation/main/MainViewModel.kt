package com.dutech.kioskoauthmanager.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dutech.kioskoauthmanager.domain.model.DuenoSession
import com.dutech.kioskoauthmanager.domain.usecase.autenticacion.LogoutUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Dueno.ObservarSesionUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel principal de la aplicación.
 *
 * Clean Architecture ✅:
 * - Capa de Presentación (ViewModel)
 * - Se comunica con el Dominio mediante UseCases
 * - No conoce detalles de implementación de Data ni Remote
 *
 * SOLID Principles ✅:
 * - Single Responsibility: Solo maneja la sesión del usuario
 * - Dependency Inversion: Depende de UseCases (abstracciones), no de Repositories
 * - Interface Segregation: Expone solo lo necesario para la UI
 *
 * Responsabilidades:
 * - Observación reactiva de la sesión del usuario
 * - Ejecución del logout
 * - Proveer estado de autenticación para decidir navegación
 *
 * @param observarSesionUseCase Caso de uso para observar la sesión guardada
 * @param logoutUseCase Caso de uso para cerrar sesión
 */
class MainViewModel(
    observarSesionUseCase: ObservarSesionUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    // ==================== SESIÓN DEL USUARIO ====================

    /**
     * StateFlow que emite la sesión actual del usuario.
     *
     * Reactividad ✅:
     * Este Flow se actualiza automáticamente cuando la sesión cambia en DataStore.
     *
     * Se usa para:
     * - Mostrar datos en el Header del NavigationDrawer
     * - Decidir qué pantalla mostrar al iniciar (Login o POS)
     * - Detectar cuando se cierra sesión para redirigir al Login
     *
     * SharingStarted.WhileSubscribed(5_000):
     * - Mantiene el Flow activo mientras haya suscriptores
     * - Se detiene 5 segundos después de que no haya suscriptores
     * - Ahorra recursos cuando la app está en background
     */
    val sesionActual: StateFlow<DuenoSession> = observarSesionUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DuenoSession.SESION_VACIA
        )

    // ==================== FUNCIONES PARA LA UI ====================

    /**
     * Ejecuta el proceso de logout (cerrar sesión).
     *
     * Clean Architecture ✅:
     * La lógica de logout está en el UseCase, no en el ViewModel.
     * El ViewModel solo orquesta la llamada.
     *
     * Flujo:
     * 1. Se ejecuta logoutUseCase()
     * 2. El UseCase limpia la sesión en DataStore
     * 3. El Flow sesionActual emite automáticamente SESION_VACIA
     * 4. LaunchedEffect en MainActivity detecta el cambio
     * 5. Se navega automáticamente al Login
     *
     * IMPORTANTE: No necesita callback porque la navegación
     * se maneja de forma reactiva en MainActivity.
     */
    fun cerrarSesion() {
        viewModelScope.launch {
            logoutUseCase()
            // ✅ No necesitamos callback aquí
            // La navegación se maneja reactivamente en MainActivity
        }
    }

    /**
     * Verifica si hay una sesión válida actualmente.
     *
     * Esta función es útil para verificaciones rápidas
     * sin necesidad de observar el Flow.
     *
     * @return Boolean - true si hay una sesión válida, false si no
     */
    fun hayeSesionValida(): Boolean {
        return DuenoSession.esSessionValida(sesionActual.value)
    }
}