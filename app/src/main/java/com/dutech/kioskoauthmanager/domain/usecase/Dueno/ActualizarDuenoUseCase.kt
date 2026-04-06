package com.dutech.kioskoauthmanager.domain.usecase.Dueno

import com.dutech.kioskoauthmanager.domain.model.Dueno
import com.dutech.kioskoauthmanager.domain.model.DuenoSession
import com.dutech.kioskoauthmanager.domain.repository.PerfilRepository
import com.dutech.kioskoauthmanager.domain.repository.SessionRepository

/**
 * Caso de uso para actualizar los datos del dueño.
 *
 * Este UseCase coordina dos operaciones:
 * 1. Actualiza los datos en el servidor (PerfilRepository)
 * 2. Si es exitoso, sincroniza la sesión local (SessionRepository)
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Orquestan múltiples repositories y contienen la lógica de negocio.
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: ejecutar el flujo completo
 * de actualización del perfil y sincronización de sesión.
 *
 * @param perfilRepository Repository para actualizar datos del perfil
 * @param sessionRepository Repository para sincronizar la sesión local
 */
class ActualizarDuenoUseCase(
    private val perfilRepository: PerfilRepository,
    private val sessionRepository: SessionRepository
) {

    /**
     * Ejecuta el flujo completo de actualización del perfil.
     *
     * Pasos que realiza:
     * 1. Valida que el ID del dueño sea válido
     * 2. Valida que al menos un campo se esté actualizando
     * 3. Actualiza los datos en el servidor a través del PerfilRepository
     * 4. Si es exitoso, sincroniza la sesión local con los datos actualizados
     * 5. Retorna el resultado
     *
     * Esta función es suspend porque realiza operaciones de I/O (red y disco).
     * Debe llamarse desde una coroutine.
     *
     * @param idDueno El ID del dueño a actualizar (obligatorio)
     * @param primerNombre Nuevo primer nombre (opcional, null = no actualizar)
     * @param segundoNombre Nuevo segundo nombre (opcional, null = no actualizar)
     * @param primerApellido Nuevo primer apellido (opcional, null = no actualizar)
     * @param segundoApellido Nuevo segundo apellido (opcional, null = no actualizar)
     * @param apodo Nuevo apodo (opcional, null = no actualizar)
     * @param contrasena Nueva contraseña (opcional, null = no actualizar)
     * @param fotoUrl Nueva URL de foto (opcional, null = no actualizar)
     * @param seEligioNuevaFoto Indica si el usuario eligió una nueva foto (opcional, false = no escogió nueva foto)
     * @return Result<Dueno> - Success con los datos actualizados o Failure con error
     */
    suspend operator fun invoke(
        idDueno: Int,
        primerNombre: String? = null,
        segundoNombre: String? = null,
        primerApellido: String? = null,
        segundoApellido: String? = null,
        apodo: String? = null,
        contrasena: String? = null,
        fotoUrl: String? = null,
        seEligioNuevaFoto: Boolean = false, // Escogio nueva foto
        seEliminoFoto: Boolean = false // Elimino la foto
    ): Result<Dueno> {
        // ==================== VALIDACIÓN DE ENTRADA ====================

        // Validamos que el ID sea válido
        if (idDueno <= 0) {
            return Result.failure(
                Exception("El ID del dueño debe ser mayor a 0")
            )
        }

        // Validamos que al menos un campo se esté actualizando
        val hayAlgunCambio = listOfNotNull(
            primerNombre,
            segundoNombre,
            primerApellido,
            segundoApellido,
            apodo,
            contrasena
        ).isNotEmpty() || seEligioNuevaFoto || seEliminoFoto

        if (!hayAlgunCambio) {
            return Result.failure(
                Exception("Debe actualizar al menos un campo")
            )
        }

        // ==================== ACTUALIZACIÓN EN EL SERVIDOR ====================

        // Ejecutamos la actualización a través del repository
        val resultadoActualizacion = perfilRepository.actualizarDueno(
            idDueno = idDueno,
            primerNombre = primerNombre,
            segundoNombre = segundoNombre,
            primerApellido = primerApellido,
            segundoApellido = segundoApellido,
            apodo = apodo,
            contrasena = contrasena,
            fotoUrl = fotoUrl
        )

        // ==================== SINCRONIZACIÓN DE SESIÓN LOCAL ====================

        return when {
            resultadoActualizacion.isSuccess -> {
                // Obtenemos el objeto Dueno actualizado
                val duenoActualizado = resultadoActualizacion.getOrNull()!!

                try {

                    println("--------------------------------------------------")
                    println("DEBUG SERVIDOR")
                    println("idDueno: ${duenoActualizado.idDueno}")
                    println("apodo: ${duenoActualizado.apodo}")
                    println("correo: ${duenoActualizado.correo}")
                    println("FOTO URL SERVIDOR: ${duenoActualizado.fotoUrl}")
                    println("--------------------------------------------------")

                    // Sincronizamos la sesión local con los datos actualizados
                    // Solo sincronizamos los campos que están en DuenoSession
                    val nuevaSesion = DuenoSession(
                        idDueno = duenoActualizado.idDueno,
                        apodo = duenoActualizado.apodo,
                        correo = duenoActualizado.correo,
                        fotoUrl = duenoActualizado.fotoUrl
                    )

                    // Guardamos la sesión actualizada
                    sessionRepository.sincronizarSesion(nuevaSesion)

                    // Retornamos éxito con el objeto actualizado
                    Result.success(duenoActualizado)

                } catch (e: Exception) {
                    // Si falla la sincronización local, aún retornamos éxito
                    // porque la actualización en el servidor fue exitosa
                    // Solo logueamos el error (en producción usar un logger)
                    println("Advertencia: No se pudo sincronizar la sesión local: ${e.message}")
                    Result.success(duenoActualizado)
                }
            }
            resultadoActualizacion.isFailure -> {
                // Si la actualización falló, propagamos el error
                val exception = resultadoActualizacion.exceptionOrNull()
                    ?: Exception("Error desconocido al actualizar el perfil")

                Result.failure(exception)
            }
            else -> {
                // Caso por defecto (no debería llegar aquí)
                Result.failure(
                    Exception("Estado inesperado durante la actualización")
                )
            }
        }
    }

    /**
     * Función auxiliar para validar que una contraseña sea segura.
     *
     * Criterios:
     * - Mínimo 8 caracteres
     * - Al menos una letra mayúscula
     * - Al menos una letra minúscula
     * - Al menos un número
     *
     * @param contrasena La contraseña a validar
     * @return Boolean - true si es segura, false si no
     */
    fun esContrasenaSegura(contrasena: String): Boolean {
        if (contrasena.length < 8) return false
        if (!contrasena.any { it.isUpperCase() }) return false
        if (!contrasena.any { it.isLowerCase() }) return false
        if (!contrasena.any { it.isDigit() }) return false
        return true
    }
}