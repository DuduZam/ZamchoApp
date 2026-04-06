//package com.dutech.kioskoauthmanager.presentation.perfil.editprofile
//
//import android.net.Uri
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.compose.foundation.background
//import androidx.compose.foundation.border
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.text.KeyboardActions
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.foundation.verticalScroll
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.focus.FocusDirection
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.platform.LocalFocusManager
//import androidx.compose.ui.text.input.ImeAction
//import androidx.compose.ui.text.input.KeyboardType
//import androidx.compose.ui.text.input.PasswordVisualTransformation
//import androidx.compose.ui.text.input.VisualTransformation
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import androidx.navigation.NavController
//import coil.compose.AsyncImage
//import com.dutech.kioskoauthmanager.R
//
///**
// * Pantalla de Modificar Perfil.
// *
// * Permite al usuario editar sus datos:
// * - Nombres y apellidos
// * - Apodo
// * - Contraseña (opcional)
// *
// * @param navController Controlador de navegación
// * @param viewModel ViewModel que maneja la lógica de la pantalla
// * @param idDueno ID del dueño a modificar
// */
//@Composable
//fun EditProfileScreen(
//    navController: NavController,
//    viewModel: EditProfileViewModel,
//    idDueno: Int
//) {
//    // Colectamos los estados del ViewModel
//    val estadoCarga by viewModel.estadoCarga.collectAsState()
//    val estadoActualizacion by viewModel.estadoActualizacion.collectAsState()
//
//    val primerNombre by viewModel.primerNombre.collectAsState()
//    val segundoNombre by viewModel.segundoNombre.collectAsState()
//    val primerApellido by viewModel.primerApellido.collectAsState()
//    val segundoApellido by viewModel.segundoApellido.collectAsState()
//    val apodo by viewModel.apodo.collectAsState()
//    val contrasena by viewModel.contrasena.collectAsState()
//    val confirmarContrasena by viewModel.confirmarContrasena.collectAsState()
//    val contrasenaVisible by viewModel.contrasenaVisible.collectAsState()
//    val fotoUrl by viewModel.fotoUrl.collectAsState()
//
//
//    // 💡 Nuevo: Estado para manejar el Snackbar
//    val snackbarHostState = remember { SnackbarHostState() }
//
//    // Cargamos los datos actuales al iniciar
//    LaunchedEffect(idDueno) {
//        viewModel.cargarDatosActuales(idDueno)
//    }
//
//    // Navegamos de vuelta cuando la actualización es exitosa
//    LaunchedEffect(estadoActualizacion) {
//        if (estadoActualizacion is EstadoActualizacion.Exitoso) {
//            // 1. Mostrar el mensaje
//            snackbarHostState.showSnackbar(
//                message = "Perfil Actualizado con éxito 😊👌",
//                duration = SnackbarDuration.Short
//            )
//            navController.navigateUp()
//        }
//    }
//
//    // 💡 Nuevo: Utilizamos Scaffold para el Snackbar
//    Scaffold(
//        snackbarHost = { SnackbarHost(snackbarHostState) },
//        topBar = {
//            // Puedes añadir un TopAppBar si lo deseas, o dejar el AppBar vacío
//            // para mostrar el botón de regreso.
//        }
//    ) { paddingValues ->
//        when (estadoCarga) {
//            is EstadoCarga.Inicial, is EstadoCarga.Cargando -> {
//                // Aplicamos el padding para evitar que la barra de navegación tape el contenido
//                ContenidoCargando(modifier = Modifier.padding(paddingValues))
//            }
//            is EstadoCarga.Exitoso -> {
//                FormularioEdicion(
//                    viewModel = viewModel,
//                    idDueno = idDueno,
//                    estadoActualizacion = estadoActualizacion,
//                    primerNombre = primerNombre,
//                    segundoNombre = segundoNombre,
//                    primerApellido = primerApellido,
//                    segundoApellido = segundoApellido,
//                    apodo = apodo,
//                    contrasena = contrasena,
//                    confirmarContrasena = confirmarContrasena,
//                    contrasenaVisible = contrasenaVisible,
//                    fotoUrl = fotoUrl,
//                    modifier = Modifier.padding(paddingValues) // 💡 Importante: aplicar padding
//                )
//            }
//            is EstadoCarga.Error -> {
//                ContenidoError(
//                    mensaje = (estadoCarga as EstadoCarga.Error).mensaje,
//                    alReintentar = { viewModel.cargarDatosActuales(idDueno) },
//                    modifier = Modifier.padding(paddingValues) // 💡 Importante: aplicar padding
//                )
//            }
//            else -> {
//                println("GG TY PAPS")
//            }
//        }
//    }
//}
//
///**
// * Componente de cargando.
// */
//@Composable
//private fun ContenidoCargando(modifier: Modifier = Modifier) {
//    Box(
//        modifier = modifier.fillMaxSize(),
//        contentAlignment = Alignment.Center
//    ) {
//        CircularProgressIndicator()
//    }
//}
//
///**
// * Componente de error.
// */
//@Composable
//private fun ContenidoError(
//    mensaje: String,
//    alReintentar: () -> Unit,
//    modifier: Modifier = Modifier
//) {
//    Box(
//        modifier = modifier.fillMaxSize(),
//        contentAlignment = Alignment.Center
//    ) {
//        Column(
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.spacedBy(16.dp)
//        ) {
//            Icon(
//                imageVector = Icons.Default.Warning,
//                contentDescription = "Error",
//                modifier = Modifier.size(64.dp),
//                tint = MaterialTheme.colorScheme.error
//            )
//            Text(text = mensaje, textAlign = TextAlign.Center)
//            Button(onClick = alReintentar) {
//                Text("Reintentar")
//            }
//        }
//    }
//}
//
///**
// * Formulario de edición.
// */
//@Composable
//private fun FormularioEdicion(
//    viewModel: EditProfileViewModel,
//    idDueno: Int,
//    estadoActualizacion: EstadoActualizacion,
//    primerNombre: String,
//    segundoNombre: String,
//    primerApellido: String,
//    segundoApellido: String,
//    apodo: String,
//    contrasena: String,
//    confirmarContrasena: String,
//    contrasenaVisible: Boolean,
//    fotoUrl: String,
//    modifier: Modifier = Modifier
//) {
//    // Obtenemos el contexto actual de la UI
//    val context = LocalContext.current
//
//    // Necesario para ocultar el teclado
//    val focusManager = LocalFocusManager.current
//
//    // Solo habilitado si no estamos guardando
//    val habilitado = estadoActualizacion !is EstadoActualizacion.Guardando
//
//    // Recogemos del ViewModel la foto que el usuario haya seleccionado
//    val fotoUriSeleccionada by viewModel.fotoUriSeleccionada.collectAsState()
//
//
//    // Este launcher abre la galería y, cuando el usuario elige una foto,
//    // se la envía directamente al ViewModel
//    val selectorDeImagen = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.GetContent()
//    ) { uri: Uri? ->
//        // uri será la foto elegida, o null si el usuario canceló
//        viewModel.seleccionarFoto(uri)
//    }
//
//    fun obtenerFotoUrl(): String? {
//        return if (!fotoUrl.isNullOrEmpty()) {
//            "http://$fotoUrl"
//        } else {
//            null
//        }
//    }
//
//    Column(
//        modifier = modifier
//            .fillMaxSize()
//            .verticalScroll(rememberScrollState())
//            .padding(24.dp),
//        verticalArrangement = Arrangement.spacedBy(16.dp)
//    ){
//
//        // ==================== INFORMACIÓN ====================
//
//        Card(
//            colors = CardDefaults.cardColors(
//                containerColor = MaterialTheme.colorScheme.secondaryContainer
//            )
//        ) {
//            Row(
//                modifier = Modifier.padding(16.dp),
//                horizontalArrangement = Arrangement.spacedBy(8.dp)
//            ) {
//                Icon(
//                    imageVector = Icons.Default.Info,
//                    contentDescription = null,
//                    tint = MaterialTheme.colorScheme.onSecondaryContainer
//                )
//                Text(
//                    text = "Modifica solo los campos que deseas cambiar. " +
//                            "Deja la contraseña en blanco si no quieres cambiarla.",
//                    style = MaterialTheme.typography.bodySmall,
//                    color = MaterialTheme.colorScheme.onSecondaryContainer
//                )
//            }
//        }
//
//        // ==================== SELECCIONAR FOTO DE PERFIL ====================
//        Box(
//            modifier = Modifier
//                .size(232.dp) // tamaño del contenedor
//                .align(Alignment.CenterHorizontally)
//                .padding(vertical = 16.dp)
//        ) {
//            AsyncImage(
//                // Prioridad: 1) foto nueva elegida → 2) foto antigua del servidor → 3) default foto de dueño
//                model = fotoUriSeleccionada ?: obtenerFotoUrl() ?: R.drawable.default_dueno,
//                contentDescription = "Foto de perfil",
//                modifier = Modifier
//                    .size(200.dp)
//                    .clip(CircleShape)
//                    .border(2.dp, Color.Gray, CircleShape), // opcional: borde alrededor
//                contentScale = ContentScale.Crop
//            )
//
//            // Solo mostramos los botones si está habilitado
//            if (habilitado) {
//                // --- BOTÓN 1: LÁPIZ (DERECHA) ---
//                IconButton(
//                    onClick = { selectorDeImagen.launch("image/*") },
//                    modifier = Modifier
//                        .align(Alignment.BottomEnd)
//                        .offset(x = (-40).dp, y = (-20).dp)
//                        .size(40.dp)
//                        .background(MaterialTheme.colorScheme.primary, CircleShape)
//                ) {
//                    Icon(
//                        imageVector = Icons.Default.Edit,
//                        contentDescription = "Cambiar foto",
//                        tint = Color.White
//                    )
//                }
//
//                // --- BOTÓN 2: ELIMINAR (Condicional) ---
//                // Solo aparece si hay una URI seleccionada actualmente O si la URL del servidor no está vacía
//                if (fotoUriSeleccionada != null || fotoUrl.isNotEmpty()) {
//                    IconButton(
//                        onClick = {
//                            viewModel.limpiarFoto()      // Borra la selección temporal
//                            viewModel.actualizarFotoUrl("") // Borra la referencia del servidor en la UI
//                        },
//                        modifier = Modifier
//                            .align(Alignment.BottomStart)
//                            .offset(x = 40.dp, y = (-20).dp)
//                            .size(40.dp)
//                            .background(MaterialTheme.colorScheme.error, CircleShape)
//                    ) {
//                        Icon(Icons.Default.Delete, "Eliminar", tint = Color.White)
//                    }
//                }
//            }
//        }
//
//        // ==================== CAMPOS DE NOMBRES ====================
//        OutlinedTextField(
//            value = primerNombre,
//            onValueChange = { viewModel.actualizarPrimerNombre(it) },
//            label = { Text("Primer Nombre *") },
//            leadingIcon = { Icon(Icons.Default.Person, null) },
//            singleLine = true,
//            keyboardOptions = KeyboardOptions(
//                imeAction = ImeAction.Next
//            ),
//            keyboardActions = KeyboardActions(
//                onNext = { focusManager.moveFocus(FocusDirection.Down) }
//            ),
//            modifier = Modifier.fillMaxWidth(),
//            enabled = habilitado
//        )
//
//        OutlinedTextField(
//            value = segundoNombre,
//            onValueChange = { viewModel.actualizarSegundoNombre(it) },
//            label = { Text("Segundo Nombre") },
//            leadingIcon = { Icon(Icons.Default.Person, null) },
//            singleLine = true,
//            keyboardOptions = KeyboardOptions(
//                imeAction = ImeAction.Next
//            ),
//            keyboardActions = KeyboardActions(
//                onNext = { focusManager.moveFocus(FocusDirection.Down) }
//            ),
//            modifier = Modifier.fillMaxWidth(),
//            enabled = habilitado
//        )
//
//        OutlinedTextField(
//            value = primerApellido,
//            onValueChange = { viewModel.actualizarPrimerApellido(it) },
//            label = { Text("Primer Apellido *") },
//            leadingIcon = { Icon(Icons.Default.Person, null) },
//            singleLine = true,
//            keyboardOptions = KeyboardOptions(
//                imeAction = ImeAction.Next
//            ),
//            keyboardActions = KeyboardActions(
//                onNext = { focusManager.moveFocus(FocusDirection.Down) }
//            ),
//            modifier = Modifier.fillMaxWidth(),
//            enabled = habilitado
//        )
//
//        OutlinedTextField(
//            value = segundoApellido,
//            onValueChange = { viewModel.actualizarSegundoApellido(it) },
//            label = { Text("Segundo Apellido *") },
//            leadingIcon = { Icon(Icons.Default.Person, null) },
//            singleLine = true,
//            keyboardOptions = KeyboardOptions(
//                imeAction = ImeAction.Next
//            ),
//            keyboardActions = KeyboardActions(
//                onNext = { focusManager.moveFocus(FocusDirection.Down) }
//            ),
//            modifier = Modifier.fillMaxWidth(),
//            enabled = habilitado
//        )
//
//        OutlinedTextField(
//            value = apodo,
//            onValueChange = { viewModel.actualizarApodo(it) },
//            label = { Text("Apodo") },
//            leadingIcon = { Icon(Icons.Default.AccountCircle, null) },
//            placeholder = { Text("@tunombre") },
//            singleLine = true,
//            keyboardOptions = KeyboardOptions(
//                imeAction = ImeAction.Next
//            ),
//            keyboardActions = KeyboardActions(
//                onNext = { focusManager.moveFocus(FocusDirection.Down) }
//            ),
//            modifier = Modifier.fillMaxWidth(),
//            enabled = habilitado
//        )
//
//        Divider()
//
//        // ==================== SECCIÓN DE CONTRASEÑA ====================
//
//        Text(
//            text = "Cambiar Contraseña (Opcional)",
//            style = MaterialTheme.typography.titleMedium
//        )
//
//        OutlinedTextField(
//            value = contrasena,
//            onValueChange = { viewModel.actualizarContrasena(it) },
//            label = { Text("Nueva Contraseña") },
//            leadingIcon = { Icon(Icons.Default.Lock, null) },
//            trailingIcon = {
//                IconButton(onClick = { viewModel.alternarVisibilidadContrasena() }) {
//                    Icon(
//                        imageVector = if (contrasenaVisible)
//                            Icons.Default.Visibility
//                        else
//                            Icons.Default.VisibilityOff,
//                        contentDescription = if (contrasenaVisible)
//                            "Ocultar"
//                        else
//                            "Mostrar"
//                    )
//                }
//            },
//            visualTransformation = if (contrasenaVisible)
//                VisualTransformation.None
//            else
//                PasswordVisualTransformation(),
//            singleLine = true,
//            keyboardOptions = KeyboardOptions(
//                keyboardType = KeyboardType.Password,
//                imeAction = ImeAction.Next
//            ),
//            keyboardActions = KeyboardActions(
//                onNext = { focusManager.moveFocus(FocusDirection.Down) }
//            ),
//            modifier = Modifier.fillMaxWidth(),
//            enabled = habilitado
//        )
//
//        OutlinedTextField(
//            value = confirmarContrasena,
//            onValueChange = { viewModel.actualizarConfirmarContrasena(it) },
//            label = { Text("Confirmar Contraseña") },
//            leadingIcon = { Icon(Icons.Default.Lock, null) },
//            visualTransformation = if (contrasenaVisible)
//                VisualTransformation.None
//            else
//                PasswordVisualTransformation(),
//            singleLine = true,
//            keyboardOptions = KeyboardOptions(
//                keyboardType = KeyboardType.Password,
//                imeAction = ImeAction.Done
//            ),
//            keyboardActions = KeyboardActions(
//                onDone = {
//                    focusManager.clearFocus()
//                    if (primerNombre.isNotBlank() && primerApellido.isNotBlank() && segundoApellido.isNotBlank()) {
//                        viewModel.guardarCambios(context = context, idDueno = idDueno)
//                    }
//                }
//            ),
//            modifier = Modifier.fillMaxWidth(),
//            enabled = habilitado
//        )
//
//        // ==================== MENSAJE DE ERROR ====================
//
//        if (estadoActualizacion is EstadoActualizacion.Error) {
//            Card(
//                colors = CardDefaults.cardColors(
//                    containerColor = MaterialTheme.colorScheme.errorContainer
//                )
//            ) {
//                Text(
//                    text = estadoActualizacion.mensaje,
//                    style = MaterialTheme.typography.bodyMedium,
//                    color = MaterialTheme.colorScheme.onErrorContainer,
//                    modifier = Modifier.padding(16.dp)
//                )
//            }
//        }
//
//        // ==================== BOTONES ====================
//
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//            OutlinedButton(
//                onClick = {
//                    viewModel.resetearEstadoActualizacion()
//                    // Navegar de vuelta sin guardar
//                    // TODO: Mostrar diálogo de confirmación si hay cambios
//                },
//                modifier = Modifier.weight(1f),
//                enabled = habilitado
//            ) {
//                Text("Cancelar")
//            }
//
//            Button(
//                onClick = { viewModel.guardarCambios(context = context, idDueno = idDueno) },
//                modifier = Modifier.weight(1f),
//                enabled = habilitado &&
//                        primerNombre.isNotBlank() &&
//                        primerApellido.isNotBlank() &&
//                        segundoApellido.isNotBlank()
//            ) {
//                if (estadoActualizacion is EstadoActualizacion.Guardando) {
//                    CircularProgressIndicator(
//                        modifier = Modifier.size(20.dp),
//                        color = MaterialTheme.colorScheme.onPrimary
//                    )
//                } else {
//                    Icon(Icons.Default.Check, null)
//                    Spacer(Modifier.width(8.dp))
//                    Text("Guardar")
//                }
//            }
//        }
//
//        // Espacio al final
//        Spacer(modifier = Modifier.height(16.dp))
//    }
//}