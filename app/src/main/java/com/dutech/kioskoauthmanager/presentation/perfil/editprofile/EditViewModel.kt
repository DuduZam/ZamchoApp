//package com.dutech.kioskoauthmanager.presentation.perfil.editprofile
//
//import android.content.Context
//import android.net.Uri
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.dutech.kioskoauthmanager.core.utils.uriToWebpFile
//import com.dutech.kioskoauthmanager.domain.model.Dueno
//import com.dutech.kioskoauthmanager.domain.repository.ImageRepository
//import com.dutech.kioskoauthmanager.domain.usecase.Dueno.ActualizarDuenoUseCase
//import com.dutech.kioskoauthmanager.domain.usecase.Dueno.ObtenerDuenoUseCase
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.asStateFlow
//import kotlinx.coroutines.launch
//
///**
// * ViewModel para la pantalla de Modificar Perfil.
// *
// * Este ViewModel maneja:
// * - Carga de datos actuales del dueño
// * - Estado de los campos del formulario
// * - Validación de campos
// * - Ejecución de la actualización
// * - Estados de la UI (cargando, éxito, error)
// *
// * MVVM Pattern: El ViewModel expone estados observables (StateFlow)
// * y funciones para que la UI interactúe con la lógica de negocio.
// *
// * @param obtenerDuenoUseCase Caso de uso para obtener los datos actuales
// * @param actualizarDuenoUseCase Caso de uso para actualizar los datos
// */
//class EditProfileViewModel(
//    private val obtenerDuenoUseCase: ObtenerDuenoUseCase,
//    private val actualizarDuenoUseCase: ActualizarDuenoUseCase,
//    private val imageRepository: ImageRepository
//) : ViewModel() {
//
//    // ==================== ESTADO DE CARGA INICIAL ====================
//
//    /**
//     * Estado privado mutable de carga de datos iniciales.
//     */
//    private val _estadoCarga = MutableStateFlow<EstadoCarga>(EstadoCarga.Inicial)
//
//    /**
//     * Estado público inmutable de carga de datos iniciales.
//     */
//    val estadoCarga: StateFlow<EstadoCarga> = _estadoCarga.asStateFlow()
//
//    // ==================== ESTADOS DE LOS CAMPOS ====================
//
//    private val _primerNombre = MutableStateFlow("")
//    val primerNombre: StateFlow<String> = _primerNombre.asStateFlow()
//
//    private val _segundoNombre = MutableStateFlow("")
//    val segundoNombre: StateFlow<String> = _segundoNombre.asStateFlow()
//
//    private val _primerApellido = MutableStateFlow("")
//    val primerApellido: StateFlow<String> = _primerApellido.asStateFlow()
//
//    private val _segundoApellido = MutableStateFlow("")
//    val segundoApellido: StateFlow<String> = _segundoApellido.asStateFlow()
//
//    private val _apodo = MutableStateFlow("")
//    val apodo: StateFlow<String> = _apodo.asStateFlow()
//
//    private val _contrasena = MutableStateFlow("")
//    val contrasena: StateFlow<String> = _contrasena.asStateFlow()
//
//    private val _confirmarContrasena = MutableStateFlow("")
//    val confirmarContrasena: StateFlow<String> = _confirmarContrasena.asStateFlow()
//
//    private val _contrasenaVisible = MutableStateFlow(false)
//    val contrasenaVisible: StateFlow<Boolean> = _contrasenaVisible.asStateFlow()
//
//    // fotoUrl es lo que ya existe, lo que se carga del servidor.
//    private val _fotoUrl = MutableStateFlow("")
//    val fotoUrl: StateFlow<String> = _fotoUrl.asStateFlow()
//
//    // ==================== SELECCIÓN DE IMAGEN ====================
//    // fotoUriSeleccionada Lo que el usuario quiere que exista
//    private val _fotoUriSeleccionada = MutableStateFlow<Uri?>(null)
//    val fotoUriSeleccionada: StateFlow<Uri?> = _fotoUriSeleccionada.asStateFlow()
//
//    fun seleccionarFoto(uri: Uri?) {
//        _fotoUriSeleccionada.value = uri
//    }
//
//    fun limpiarFoto() {
//        _fotoUriSeleccionada.value = null
//    }
//
//    // ==================== ESTADO DE ACTUALIZACIÓN ====================
//
//    /**
//     * Estado privado mutable del proceso de actualización.
//     */
//    private val _estadoActualizacion = MutableStateFlow<EstadoActualizacion>(EstadoActualizacion.Inicial)
//
//    /**
//     * Estado público inmutable del proceso de actualización.
//     */
//    val estadoActualizacion: StateFlow<EstadoActualizacion> = _estadoActualizacion.asStateFlow()
//
//    // ==================== DATOS ORIGINALES ====================
//
//    /**
//     * Guardamos los datos originales para comparar cambios.
//     */
//    private var duenoOriginal: Dueno? = null
//
//    // ==================== FUNCIONES DE CARGA ====================
//
//    /**
//     * Carga los datos actuales del dueño.
//     */
//    fun cargarDatosActuales(idDueno: Int) {
//        viewModelScope.launch {
//            _estadoCarga.value = EstadoCarga.Cargando
//
//            val resultado = obtenerDuenoUseCase(idDueno)
//
//            when {
//                resultado.isSuccess -> {
//                    val dueno = resultado.getOrNull()!!
//                    duenoOriginal = dueno
//
//                    // Llenamos los campos con los datos actuales
//                    _primerNombre.value = dueno.primerNombre
//                    _segundoNombre.value = dueno.segundoNombre ?: ""
//                    _primerApellido.value = dueno.primerApellido
//                    _segundoApellido.value = dueno.segundoApellido
//                    _apodo.value = dueno.apodo ?: ""
//                    // CREADA para la fotoUrl
//                    _fotoUrl.value = dueno.fotoUrl ?: ""
//                    _fotoUriSeleccionada.value = null
//
//                    _estadoCarga.value = EstadoCarga.Exitoso
//                }
//                resultado.isFailure -> {
//                    val mensaje = resultado.exceptionOrNull()?.message
//                        ?: "Error al cargar los datos"
//                    _estadoCarga.value = EstadoCarga.Error(mensaje)
//                }
//            }
//        }
//    }
//
//    // ==================== FUNCIONES PARA ACTUALIZAR CAMPOS ====================
//
//    fun actualizarPrimerNombre(valor: String) {
//        _primerNombre.value = valor
//    }
//
//    fun actualizarSegundoNombre(valor: String) {
//        _segundoNombre.value = valor
//    }
//
//    fun actualizarPrimerApellido(valor: String) {
//        _primerApellido.value = valor
//    }
//
//    fun actualizarSegundoApellido(valor: String) {
//        _segundoApellido.value = valor
//    }
//
//    fun actualizarApodo(valor: String) {
//        _apodo.value = valor
//    }
//
//    fun actualizarContrasena(valor: String) {
//        _contrasena.value = valor
//    }
//
//    fun actualizarFotoUrl(valor: String) {
//        _fotoUrl.value = valor
//    }
//
//    fun actualizarConfirmarContrasena(valor: String) {
//        _confirmarContrasena.value = valor
//    }
//
//    fun alternarVisibilidadContrasena() {
//        _contrasenaVisible.value = !_contrasenaVisible.value
//    }
//
//    // ==================== FUNCIÓN PARA GUARDAR CAMBIOS ====================
//
//    /**
//     * Ejecuta la actualización del perfil.
//     */
//    fun guardarCambios(context: Context, idDueno: Int) {
//        viewModelScope.launch {
//            // Validamos los campos
//            val errorValidacion = validarCampos()
//            if (errorValidacion != null) {
//                _estadoActualizacion.value = EstadoActualizacion.Error(errorValidacion)
//                return@launch
//            }
//
//            _estadoActualizacion.value = EstadoActualizacion.Guardando
//
//            // -------------------------------------------------------------
//            //                 PROCESO DE SUBIDA DE IMAGEN
//            // -------------------------------------------------------------
//
//            // 1. Crea una variable limpia al inicio del proceso
//            var fotoUrlParaEnviar: String? = _fotoUrl.value.ifBlank { null }
//            var seEligioNuevaFoto = false // <-- Flag local
//
//            val uriSeleccionada = _fotoUriSeleccionada.value
//
//            // Si el usuario seleccionó una imagen NUEVA de la galería...
//            if (uriSeleccionada != null) {
//                // A. Convertir Uri -> Archivo WebP (usando tu utilidad)
//                val archivoWebP = uriToWebpFile(context, uriSeleccionada)
//
//                if (archivoWebP != null) {
//                    // B. Subir a FastAPI
//                    val resultadoSubida = imageRepository.uploadProfileImage(idDueno = idDueno, imageFile = archivoWebP)
//
//
//                    if (resultadoSubida.isSuccess) {
//                        // C. ¡Éxito! Obtenemos la URL nueva del servidor
//                        // Ejemplo: "/imagenes/perfil/Dueno1_2025.webp"
//                        val urlServidor = resultadoSubida.getOrNull()
//                        if (!urlServidor.isNullOrEmpty()) {
//                            // AQUÍ: Construyes la URL completa de una vez
//                            fotoUrlParaEnviar = "192.168.100.65:8000/api$urlServidor"
//                            seEligioNuevaFoto = true // <-- Marcamos que hubo elección exitosa
//                        }
//                    } else {
//                        // D. Falló la subida (Internet, servidor caído, etc.)
////                        println("Dime klk pasa: $urlFinalParaActualizar")
////                        _estadoActualizacion.value = EstadoActualizacion.Error("Error al subir la imagen. Intenta de nuevo.")
////                        return@launch // Detenemos tod0, no actualizamos el perfil
//                        // D. Falló la subida
//                        val errorReal = resultadoSubida.exceptionOrNull()
//                        println("🚨 ERROR FATAL SUBIENDO FOTO: ${errorReal?.message}") // <--- Agrega esto
//                        errorReal?.printStackTrace() // <--- Y esto para ver detalles en el Logcat
//
//                        _estadoActualizacion.value = EstadoActualizacion.Error("Error al subir la imagen. Intenta de nuevo.")
//                        return@launch
//                    }
//                    // Opcional: Borrar el archivo temporal para limpiar caché
//                    archivoWebP.delete()
//                } else {
//                    _estadoActualizacion.value = EstadoActualizacion.Error("Error al procesar la imagen seleccionada.")
//                    return@launch
//                }
//            }
//
//            // Determinamos qué campos cambiaron
//            val primerNombreCambio = if (_primerNombre.value != duenoOriginal?.primerNombre) _primerNombre.value else null
//            val segundoNombreCambio = if (_segundoNombre.value != (duenoOriginal?.segundoNombre ?: "")) {
//                _segundoNombre.value.ifBlank { null }
//            } else null
//            val primerApellidoCambio = if (_primerApellido.value != duenoOriginal?.primerApellido) _primerApellido.value else null
//            val segundoApellidoCambio = if (_segundoApellido.value != duenoOriginal?.segundoApellido) _segundoApellido.value else null
//            val apodoCambio = if (_apodo.value != (duenoOriginal?.apodo ?: "")) {
//                _apodo.value.ifBlank { null }
//            } else null
//            val contrasenaCambio = if (_contrasena.value.isNotBlank()) _contrasena.value else null
//
//            val seEliminoFoto = _fotoUrl.value.isEmpty() && !duenoOriginal?.fotoUrl.isNullOrEmpty()
//            val fotoUrlCambio: String? = when {
//                // 1. Si hay una nueva foto seleccionada, usamos la que se acaba de subir
//                fotoUriSeleccionada != null -> fotoUrlParaEnviar
//
//                // 2. Si NO hay selección nueva Y la URL actual está vacía (""),
//                // pero originalmente había una foto, mandamos null para borrarla.
//                seEliminoFoto -> null
//
//                // 3. En cualquier otro caso, no enviamos cambios de foto
//                else -> null
//            }
//            // val fotoUrlCambio = if (uriSeleccionada != null) fotoUrlParaEnviar else null
//            println("fotoUrl: ${_fotoUrl.value}")
//            println("fotoUrlParaEnviar: $fotoUrlParaEnviar")
//            println("fotoUrlCambio: $fotoUrlCambio")
//            println("seEligioNuevaFoto: $seEligioNuevaFoto")
//
//            // Ejecutamos la actualización
//            val resultado = actualizarDuenoUseCase(
//                idDueno = idDueno,
//                primerNombre = primerNombreCambio,
//                segundoNombre = segundoNombreCambio,
//                primerApellido = primerApellidoCambio,
//                segundoApellido = segundoApellidoCambio,
//                apodo = apodoCambio,
//                contrasena = contrasenaCambio,
//                fotoUrl = fotoUrlCambio,
//                seEligioNuevaFoto = seEligioNuevaFoto,
//                seEliminoFoto = seEliminoFoto
//            )
//
//            _estadoActualizacion.value = when {
//                resultado.isSuccess -> EstadoActualizacion.Exitoso
//                resultado.isFailure -> {
//                    val mensaje = resultado.exceptionOrNull()?.message ?: "Error al actualizar"
//                    EstadoActualizacion.Error(mensaje)
//                }
//                else -> EstadoActualizacion.Error("Estado inesperado")
//            }
//        }
//    }
//
//    /**
//     * Valida los campos del formulario.
//     */
//    private fun validarCampos(): String? {
//        if (_primerNombre.value.isBlank()) {
//            return "El primer nombre es obligatorio"
//        }
//        if (_primerApellido.value.isBlank()) {
//            return "El primer apellido es obligatorio"
//        }
//        if (_segundoApellido.value.isBlank()) {
//            return "El segundo apellido es obligatorio"
//        }
//
//        //Borrar si no quieres que la contraseña sea muy exigente, forrar la funcion esContrasenaSegura tambien
//        // Si se ingresó una contraseña, validar que sea segura y coincidan
//        if (_contrasena.value.isNotBlank()) {
//            if (!actualizarDuenoUseCase.esContrasenaSegura(_contrasena.value)) {
//                return "La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número"
//            }
//            if (_contrasena.value != _confirmarContrasena.value) {
//                return "Las contraseñas no coinciden"
//            }
//        }
//        return null
//    }
//
//    fun resetearEstadoActualizacion() {
//        _estadoActualizacion.value = EstadoActualizacion.Inicial
//    }
//}
//
///**
// * Estados de carga inicial de datos.
// */
//sealed class EstadoCarga {
//    data object Inicial : EstadoCarga()
//    data object Cargando : EstadoCarga()
//    data object Exitoso : EstadoCarga()
//    data class Error(val mensaje: String) : EstadoCarga()
//}
//
///**
// * Estados del proceso de actualización.
// */
//sealed class EstadoActualizacion {
//    data object Inicial : EstadoActualizacion()
//    data object Guardando : EstadoActualizacion()
//    data object Exitoso : EstadoActualizacion()
//    data class Error(val mensaje: String) : EstadoActualizacion()
//}