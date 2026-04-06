package com.dutech.kioskoauthmanager.domain.repository

import com.dutech.kioskoauthmanager.domain.model.DuenoSession
import kotlinx.coroutines.flow.Flow

/**
 * Interfaz del repositorio de sesión (persistencia local).
 *
 * Define el contrato para manejar la sesión del usuario guardada localmente.
 * Esta interfaz pertenece a la capa de DOMINIO y NO conoce sobre DataStore, Proto,
 * ni ninguna tecnología de implementación.
 *
 * SOLID - Dependency Inversion Principle:
 * Las capas superiores (ViewModel) dependen de esta ABSTRACCIÓN,
 * no de la implementación concreta (SessionRepositoryImpl).
 *
 * Responsabilidad única (SRP):
 * Solo se encarga de la persistencia local de la sesión.
 * NO maneja autenticación con el servidor (eso es AutenticacionRepository).
 */
interface SessionRepository {

    /**
     * Obtiene la sesión guardada como un Flow reactivo.
     *
     * Flow emite automáticamente cuando la sesión cambia, permitiendo
     * que la UI se actualice en tiempo real.
     *
     * @return Flow<DuenoSession> - Stream reactivo con los datos de la sesión
     */
    fun obtenerSesionGuardada(): Flow<DuenoSession>

    /**
     * Guarda la sesión del usuario localmente.
     *
     * Esta función se llama después de un login exitoso para persistir
     * los datos y mantener al usuario autenticado.
     *
     * @param session La sesión del dueño a guardar
     */
    suspend fun guardarSesion(session: DuenoSession)

    /**
     * Limpia la sesión guardada (logout).
     *
     * Elimina todos los datos de la sesión, dejando al usuario desautenticado.
     * Se llama cuando:
     * - El usuario cierra sesión manualmente
     * - El usuario elimina su cuenta (después de eliminar_dueno exitoso)
     */
    suspend fun cerrarSesion()

    /**
     * Actualiza la sesión local después de modificar el perfil.
     *
     * Esta función se llama DESPUÉS de que actualizar_dueno sea exitoso.
     * Sincroniza los datos locales con los cambios hechos en el servidor.
     *
     * Esto mantiene el NavigationDrawer actualizado sin necesidad de
     * hacer otra query al servidor.
     *
     * @param session La nueva sesión con los datos actualizados del servidor
     */
    suspend fun sincronizarSesion(session: DuenoSession)
}