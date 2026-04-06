package com.dutech.kioskoauthmanager.data.repository

import com.dutech.kioskoauthmanager.data.local.datasource.LocalDataSource
import com.dutech.kioskoauthmanager.data.mapper.toDomain
import com.dutech.kioskoauthmanager.data.mapper.toProto
import com.dutech.kioskoauthmanager.domain.model.DuenoSession
import com.dutech.kioskoauthmanager.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementación del repositorio de sesión.
 *
 * Esta clase implementa la interfaz SessionRepository y actúa como intermediario
 * entre la capa de dominio y la capa de datos (DataStore).
 *
 * Clean Architecture: Esta clase pertenece a la capa de DATA.
 * Coordina entre el DataSource local y convierte los datos usando mappers.
 *
 * @param localDataSource Fuente de datos local (DataStore) inyectada
 */
class SessionRepositoryImpl(
    private val localDataSource: LocalDataSource
) : SessionRepository {

    /**
     * Obtiene la sesión guardada como un Flow reactivo.
     *
     * Este Flow transforma automáticamente los datos de Proto a Domain:
     * DuenoSessionProto (DataStore) → DuenoSession (Domain)
     *
     * Cada vez que DataStore emite un nuevo valor, el map lo convierte y
     * lo emite como DuenoSession para que la UI lo consuma.
     *
     * @return Flow<DuenoSession> - Stream reactivo con la sesión
     */
    override fun obtenerSesionGuardada(): Flow<DuenoSession> {
        // Obtenemos el Flow de Proto desde el DataSource
        return localDataSource.obtenerSesion()
            // Transformamos cada emisión de Proto a Domain usando el mapper
            .map { duenoSessionProto ->
                duenoSessionProto.toDomain()
            }
    }

    /**
     * Guarda la sesión del usuario localmente.
     *
     * Convierte la sesión de Domain a Proto y la persiste en DataStore.
     * Domain (DuenoSession) → Proto (DuenoSessionProto) → DataStore
     *
     * Esta función se llama después de un login exitoso para mantener
     * al usuario autenticado entre sesiones de la app.
     *
     * @param session La sesión del dueño a guardar
     */
    override suspend fun guardarSesion(session: DuenoSession) {
        // Convertimos la sesión de Domain a Proto usando el mapper
        val sessionProto = session.toProto()

        // Guardamos el Proto en DataStore a través del DataSource
        localDataSource.guardarSesion(sessionProto)
    }

    /**
     * Limpia la sesión guardada (logout).
     *
     * Elimina todos los datos de la sesión del DataStore.
     *
     * Se llama en dos escenarios:
     * 1. Usuario cierra sesión manualmente (botón "Cerrar Sesión")
     * 2. Usuario elimina su cuenta (después de eliminar_dueno exitoso)
     */
    override suspend fun cerrarSesion() {
        // Delegamos la limpieza al DataSource
        localDataSource.limpiarSesion()
    }

    /**
     * Sincroniza la sesión local con los datos actualizados del servidor.
     *
     * Esta función se llama DESPUÉS de que una mutación de perfil sea exitosa:
     * - actualizar_dueno (cambió apodo, foto, etc.)
     *
     * Flujo:
     * 1. Usuario modifica perfil en la UI
     * 2. Se ejecuta actualizar_dueno (PerfilRepository)
     * 3. Si es exitoso, se llama a esta función
     * 4. El NavigationDrawer se actualiza automáticamente (gracias al Flow)
     *
     * @param session La nueva sesión con los datos actualizados
     */
    override suspend fun sincronizarSesion(session: DuenoSession) {
        // Convertimos y guardamos la nueva sesión
        // Esto es básicamente lo mismo que guardarSesion(),
        // pero el nombre es más descriptivo del caso de uso
        val sessionProto = session.toProto()
        localDataSource.guardarSesion(sessionProto)
    }
}