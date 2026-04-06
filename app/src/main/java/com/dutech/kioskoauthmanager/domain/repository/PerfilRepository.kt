package com.dutech.kioskoauthmanager.domain.repository

import com.dutech.kioskoauthmanager.domain.model.Dueno

/**
 * Interfaz del repositorio de perfil.
 *
 * Define el contrato para manejar las operaciones relacionadas con el perfil del dueño.
 * Esta interfaz pertenece a la capa de DOMINIO y NO conoce sobre GraphQL, Apollo,
 * ni ninguna tecnología de implementación.
 *
 * SOLID - Dependency Inversion Principle:
 * Las capas superiores (UseCase, ViewModel) dependen de esta ABSTRACCIÓN,
 * no de la implementación concreta (PerfilRepositoryImpl).
 *
 * SOLID - Single Responsibility Principle:
 * Solo se encarga de operaciones del perfil del dueño.
 * NO maneja autenticación (eso es AutenticacionRepository)
 * NO maneja persistencia local (eso es SessionRepository)
 */
interface PerfilRepository {

    /**
     * Obtiene los datos completos del dueño desde el servidor.
     *
     * Ejecuta la query obtenerDueno con el ID del dueño y retorna
     * todos sus datos (nombres, apellidos, correo, fechas, etc).
     *
     * @param idDueno El ID del dueño a consultar
     * @return Result<Dueno> - Success con los datos del dueño o Failure con error
     */
    suspend fun obtenerDueno(idDueno: Int): Result<Dueno>

    /**
     * Actualiza los datos del dueño en el servidor.
     *
     * Ejecuta la mutation actualizarDueno y retorna el objeto actualizado.
     *
     * @param idDueno El ID del dueño a actualizar
     * @param primerNombre Nuevo primer nombre (opcional)
     * @param segundoNombre Nuevo segundo nombre (opcional)
     * @param primerApellido Nuevo primer apellido (opcional)
     * @param segundoApellido Nuevo segundo apellido (opcional)
     * @param apodo Nuevo apodo (opcional)
     * @param contrasena Nueva contraseña (opcional)
     * @param fotoUrl Nueva URL de foto (opcional)
     * @return Result<Dueno> - Success con los datos actualizados o Failure con error
     */
    suspend fun actualizarDueno(
        idDueno: Int,
        primerNombre: String?,
        segundoNombre: String?,
        primerApellido: String?,
        segundoApellido: String?,
        apodo: String?,
        contrasena: String?,
        fotoUrl: String?
    ): Result<Dueno>

    /**
     * Elimina (marca como eliminado) al dueño en el servidor.
     *
     * Ejecuta la mutation eliminarDueno que hace un soft delete.
     *
     * @param idDueno El ID del dueño a eliminar
     * @return Result<Boolean> - Success si se eliminó correctamente, Failure con error
     */
    suspend fun eliminarDueno(idDueno: Int): Result<Boolean>
}