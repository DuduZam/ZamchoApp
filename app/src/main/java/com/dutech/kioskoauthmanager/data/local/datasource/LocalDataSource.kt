package com.dutech.kioskoauthmanager.data.local.datasource

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import com.dutech.kioskoauthmanager.data.local.proto.DuenoSessionProto
import com.dutech.kioskoauthmanager.data.local.serializer.DuenoSessionSerializer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import java.io.IOException

/**
 * Fuente de datos local que maneja la persistencia de la sesión del dueño.
 *
 * Esta clase es responsable de todas las operaciones de lectura/escritura
 * en DataStore Proto. Es la única que tiene acceso directo a DataStore.
 *
 * Clean Architecture: Esta clase pertenece a la capa de DATA.
 * El Repository la usará para persistir datos localmente.
 *
 * @param context Contexto de Android necesario para acceder a DataStore
 */
class LocalDataSource(private val context: Context) {

    /**
     * Extension property que crea una instancia de DataStore para DuenoSessionProto.
     *
     * DataStore se inicializa de forma lazy (solo cuando se usa por primera vez).
     * El archivo se guardará en: /data/data/com.dutech.kioskoauthmanager/files/datastore/dueno_session.pb
     *
     * - fileName: Nombre del archivo donde se guardarán los datos
     * - serializer: El serializer que maneja la lectura/escritura de Proto
     */
    private val Context.duenoSessionDataStore: DataStore<DuenoSessionProto> by dataStore(
        fileName = "dueno_session.pb",
        serializer = DuenoSessionSerializer
    )

    /**
     * Obtiene la sesión del dueño como un Flow reactivo.
     *
     * Flow es una secuencia asíncrona que emite valores cada vez que cambian.
     * Esto permite que la UI se actualice automáticamente cuando la sesión cambia.
     *
     * Si ocurre un error de I/O al leer, emite una sesión por defecto (vacía).
     *
     * @return Flow<DuenoSessionProto> - Stream reactivo con los datos de la sesión
     */
    fun obtenerSesion(): Flow<DuenoSessionProto> {
        return context.duenoSessionDataStore.data
            .catch { exception ->
                // Si ocurre un error de I/O al leer el archivo
                if (exception is IOException) {
                    // Emitimos una sesión vacía por defecto en lugar de crashear
                    emit(DuenoSessionProto.getDefaultInstance())
                } else {
                    // Si es otro tipo de error, lo propagamos
                    throw exception
                }
            }
    }

    /**
     * Guarda la sesión del dueño en DataStore.
     *
     * Esta operación es atómica: si falla, DataStore hace rollback automáticamente.
     * La función es suspend, por lo que debe llamarse desde una coroutine.
     *
     * @param session El objeto DuenoSessionProto a guardar
     */
    suspend fun guardarSesion(session: DuenoSessionProto) {
        // updateData es una función transaccional de DataStore
        // Recibe el valor actual y retorna el nuevo valor a guardar
        context.duenoSessionDataStore.updateData {
            // Simplemente retornamos el nuevo objeto session
            // DataStore se encarga de serializarlo y guardarlo
            session
        }
    }

    /**
     * Limpia la sesión del dueño (logout).
     *
     * Guarda una sesión por defecto (vacía) en lugar de borrar el archivo.
     * Esto es más eficiente y evita recrear el archivo en el próximo login.
     *
     * La función es suspend, por lo que debe llamarse desde una coroutine.
     */
    suspend fun limpiarSesion() {
        // updateData reemplaza la sesión actual con una sesión vacía
        context.duenoSessionDataStore.updateData {
            // getDefaultInstance() retorna una sesión con valores por defecto
            // (todos los campos vacíos, sesion_activa = false)
            DuenoSessionProto.getDefaultInstance()
        }
    }

    /**
     * Actualiza parcialmente campos específicos de la sesión.
     *
     * Esta función permite modificar solo algunos campos sin reemplazar toda la sesión.
     * Útil para casos como actualizar solo la foto de perfil o el apodo.
     *
     * @param actualizador Lambda que recibe el Builder y puede modificar campos específicos
     */
    suspend fun actualizarSesionParcial(
        actualizador: DuenoSessionProto.Builder.() -> Unit
    ) {
        // updateData recibe el valor actual y retorna el nuevo valor
        context.duenoSessionDataStore.updateData { sesionActual ->
            // Creamos un Builder a partir de la sesión actual
            // Aplicamos las modificaciones del lambda
            // Y construimos el nuevo objeto Proto
            sesionActual.toBuilder()
                .apply(actualizador)
                .build()
        }
    }

    /**
     * Ejemplo de uso de actualizarSesionParcial:
     *
     * // Actualizar solo el apodo
     * localDataSource.actualizarSesionParcial {
     *     apodo = "NuevoApodo"
     * }
     *
     * // Actualizar solo la foto URL
     * localDataSource.actualizarSesionParcial {
     *     fotoUrl = "https://nueva-foto.com/imagen.jpg"
     * }
     */
}