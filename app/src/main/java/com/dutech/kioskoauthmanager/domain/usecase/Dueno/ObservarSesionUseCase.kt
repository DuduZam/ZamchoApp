package com.dutech.kioskoauthmanager.domain.usecase.Dueno

import com.dutech.kioskoauthmanager.domain.model.DuenoSession
import com.dutech.kioskoauthmanager.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow

/**
 * Caso de uso para observar la sesión guardada de forma reactiva.
 *
 * Este UseCase permite que la UI se suscriba a los cambios de la sesión
 * y se actualice automáticamente cuando la sesión cambia.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Proporcionan una interfaz simple y clara para que la UI consuma datos.
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: proporcionar acceso reactivo
 * a la sesión guardada.
 *
 * Casos de uso:
 * - Mostrar datos del usuario en NavigationDrawer
 * - Decidir si mostrar pantalla de Login o Home al iniciar la app
 * - Actualizar la UI automáticamente cuando la sesión cambia
 *
 * @param sessionRepository Repository para acceder a la sesión local
 */
class ObservarSesionUseCase(
    private val sessionRepository: SessionRepository
) {

    /**
     * Retorna un Flow reactivo con la sesión guardada.
     *
     * Flow es un stream asíncrono que emite valores cada vez que cambian.
     * Cuando la sesión se actualiza en DataStore, el Flow emite automáticamente
     * el nuevo valor y la UI se actualiza.
     *
     * Ventajas de usar Flow:
     * - La UI se actualiza automáticamente sin necesidad de polling
     * - Eficiente: solo emite cuando realmente hay cambios
     * - Lifecycle-aware: se cancela automáticamente cuando el componente se destruye
     *
     * Esta función NO es suspend porque retorna un Flow.
     * El Flow se puede colectar desde una coroutine.
     *
     * @return Flow<DuenoSession> - Stream reactivo con los datos de la sesión
     */
    operator fun invoke(): Flow<DuenoSession> {
        // Simplemente delegamos al repository
        // El repository se encarga de transformar DuenoSessionProto a DuenoSession
        return sessionRepository.obtenerSesionGuardada()
    }

    /**
     * Ejemplo de uso desde un ViewModel con StateFlow:
     *
     * class MainViewModel(
     *     observarSesionUseCase: ObservarSesionUseCase
     * ) : ViewModel() {
     *
     *     // Convertimos el Flow a StateFlow para Compose
     *     val sesionActual: StateFlow<DuenoSession> = observarSesionUseCase()
     *         .stateIn(
     *             scope = viewModelScope,
     *             started = SharingStarted.WhileSubscribed(5000),
     *             initialValue = DuenoSession.SESION_VACIA
     *         )
     * }
     */

    /**
     * Ejemplo de uso desde Compose UI:
     *
     * @Composable
     * fun NavigationDrawerContent(viewModel: MainViewModel) {
     *     // Colectamos el StateFlow como State
     *     val sesion by viewModel.sesionActual.collectAsState()
     *
     *     // La UI se recompone automáticamente cuando sesion cambia
     *     if (DuenoSession.esSessionValida(sesion)) {
     *         Text(text = "Hola, ${sesion.obtenerNombreParaMostrar()}")
     *
     *         if (sesion.tieneFotoPerfil()) {
     *             AsyncImage(
     *                 model = sesion.fotoUrl,
     *                 contentDescription = "Foto de perfil"
     *             )
     *         }
     *     } else {
     *         Text(text = "No has iniciado sesión")
     *     }
     * }
     */
}