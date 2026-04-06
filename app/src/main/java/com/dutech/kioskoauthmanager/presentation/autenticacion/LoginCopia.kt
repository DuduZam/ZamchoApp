//package com.dutech.kioskoauthmanager.presentation.autenticacion
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.text.KeyboardActions
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Email
//import androidx.compose.material.icons.filled.Lock
//import androidx.compose.material.icons.filled.Visibility
//import androidx.compose.material.icons.filled.VisibilityOff
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.focus.FocusDirection
//import androidx.compose.ui.platform.LocalFocusManager
//import androidx.compose.ui.text.input.ImeAction
//import androidx.compose.ui.text.input.KeyboardType
//import androidx.compose.ui.text.input.PasswordVisualTransformation
//import androidx.compose.ui.text.input.VisualTransformation
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//
///**
// * Pantalla de Login con Jetpack Compose y Material 3.
// *
// * Esta pantalla muestra un formulario de login con:
// * - Campo de correo electrónico
// * - Campo de contraseña (con opción de mostrar/ocultar)
// * - Botón de iniciar sesión
// * - Indicador de carga
// * - Mensajes de error
// *
// * @param viewModel ViewModel que maneja la lógica de la pantalla
// * @param alLoginExitoso Callback que se ejecuta cuando el login es exitoso
// */
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun LoginScreen(
//    viewModel: LoginViewModel,
//    alLoginExitoso: () -> Unit
//) {
//    // Colectamos los estados del ViewModel como States de Compose
//    // Cada vez que estos valores cambien, la UI se recompondrá automáticamente
//    val correo by viewModel.correo.collectAsState()
//    val contrasena by viewModel.contrasena.collectAsState()
//    val contrasenaVisible by viewModel.contrasenaVisible.collectAsState()
//    val estadoLogin by viewModel.estadoLogin.collectAsState()
//
//    // Efecto que observa el estado del login para navegar cuando es exitoso
//    LaunchedEffect(estadoLogin) {
//        if (estadoLogin is EstadoLogin.Exitoso) {
//            // Si el login fue exitoso, ejecutamos el callback de navegación
//            alLoginExitoso()
//        }
//    }
//
//    // FocusManager para controlar el foco entre campos
//    val focusManager = LocalFocusManager.current
//
//    // Scaffold proporciona la estructura básica de Material Design
//    Scaffold(
//        // SIN Barra superior con el título, aburrido
//        topBar = {
//            TopAppBar(
//                title = {
//                    Text(
//                        text = "Iniciar Sesión",
//                        style = MaterialTheme.typography.headlineMedium
//                    )
//                },
//                colors = TopAppBarDefaults.topAppBarColors(
//                    containerColor = MaterialTheme.colorScheme.primaryContainer,
//                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
//                )
//            )
//        }
//    ) { paddingValues ->
//        // Box para centrar el contenido en la pantalla
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(paddingValues)
//                .padding(horizontal = 24.dp),
//            contentAlignment = Alignment.Center
//        ) {
//            // Columna con el formulario de login
//            Column(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalAlignment = Alignment.CenterHorizontally,
//                verticalArrangement = Arrangement.spacedBy(16.dp)
//            ) {
//                // ==================== TÍTULO ====================
//
//                Text(
//                    text = "Bienvenido a KioskoAuth",
//                    style = MaterialTheme.typography.headlineSmall,
//                    color = MaterialTheme.colorScheme.primary,
//                    textAlign = TextAlign.Center
//                )
//
//                Spacer(modifier = Modifier.height(8.dp))
//
//                // ==================== CAMPO DE CORREO ====================
//
//                OutlinedTextField(
//                    value = correo,
//                    onValueChange = {
//                        // Actualizamos el valor en el ViewModel
//                        viewModel.actualizarCorreo(it)
//                        // Reseteamos el estado de error cuando el usuario empieza a escribir
//                        if (estadoLogin is EstadoLogin.Error) {
//                            viewModel.resetearEstado()
//                        }
//                    },
//                    label = { Text("Correo electrónico") },
//                    placeholder = { Text("ejemplo@correo.com") },
//                    leadingIcon = {
//                        Icon(
//                            imageVector = Icons.Default.Email,
//                            contentDescription = "Ícono de correo"
//                        )
//                    },
//                    singleLine = true,
//                    keyboardOptions = KeyboardOptions(
//                        keyboardType = KeyboardType.Email,
//                        imeAction = ImeAction.Next
//                    ),
//                    keyboardActions = KeyboardActions(
//                        onNext = {
//                            // Al presionar "Siguiente", movemos el foco al siguiente campo
//                            focusManager.moveFocus(FocusDirection.Down)
//                        }
//                    ),
//                    modifier = Modifier.fillMaxWidth(),
//                    enabled = estadoLogin !is EstadoLogin.Cargando
//                )
//
//                // ==================== CAMPO DE CONTRASEÑA ====================
//
//                OutlinedTextField(
//                    value = contrasena,
//                    onValueChange = {
//                        // Actualizamos el valor en el ViewModel
//                        viewModel.actualizarContrasena(it)
//                        // Reseteamos el estado de error cuando el usuario empieza a escribir
//                        if (estadoLogin is EstadoLogin.Error) {
//                            viewModel.resetearEstado()
//                        }
//                    },
//                    label = { Text("Contraseña") },
//                    placeholder = { Text("Tu contraseña") },
//                    leadingIcon = {
//                        Icon(
//                            imageVector = Icons.Default.Lock,
//                            contentDescription = "Ícono de contraseña"
//                        )
//                    },
//                    trailingIcon = {
//                        // Botón para mostrar/ocultar contraseña
//                        IconButton(onClick = { viewModel.alternarVisibilidadContrasena() }) {
//                            Icon(
//                                imageVector = if (contrasenaVisible)
//                                    Icons.Default.Visibility
//                                else
//                                    Icons.Default.VisibilityOff,
//                                contentDescription = if (contrasenaVisible)
//                                    "Ocultar contraseña"
//                                else
//                                    "Mostrar contraseña"
//                            )
//                        }
//                    },
//                    visualTransformation = if (contrasenaVisible)
//                        VisualTransformation.None
//                    else
//                        PasswordVisualTransformation(),
//                    singleLine = true,
//                    keyboardOptions = KeyboardOptions(
//                        keyboardType = KeyboardType.Password,
//                        imeAction = ImeAction.Done
//                    ),
//                    keyboardActions = KeyboardActions(
//                        onDone = {
//                            // Al presionar "Listo", ocultamos el teclado y ejecutamos login
//                            focusManager.clearFocus()
//                            if (correo.isNotBlank() && contrasena.isNotBlank()) {
//                                viewModel.ejecutarLogin()
//                            }
//                        }
//                    ),
//                    modifier = Modifier.fillMaxWidth(),
//                    enabled = estadoLogin !is EstadoLogin.Cargando
//                )
//
//                Spacer(modifier = Modifier.height(8.dp))
//
//                // ==================== BOTÓN DE LOGIN ====================
//
//                Button(
//                    onClick = { viewModel.ejecutarLogin() },
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(56.dp),
//                    enabled = estadoLogin !is EstadoLogin.Cargando &&
//                            correo.isNotBlank() &&
//                            contrasena.isNotBlank()
//                ) {
//                    // Mostramos texto o indicador de carga según el estado
//                    if (estadoLogin is EstadoLogin.Cargando) {
//                        CircularProgressIndicator(
//                            modifier = Modifier.size(24.dp),
//                            color = MaterialTheme.colorScheme.onPrimary
//                        )
//                    } else {
//                        Text(
//                            text = "Iniciar Sesión",
//                            style = MaterialTheme.typography.titleMedium
//                        )
//                    }
//                }
//
//                // ==================== MENSAJE DE ERROR ====================
//
//                // Mostramos el mensaje de error si el estado es Error
//                if (estadoLogin is EstadoLogin.Error) {
//                    Card(
//                        modifier = Modifier.fillMaxWidth(),
//                        colors = CardDefaults.cardColors(
//                            containerColor = MaterialTheme.colorScheme.errorContainer
//                        )
//                    ) {
//                        Text(
//                            text = (estadoLogin as EstadoLogin.Error).mensaje,
//                            style = MaterialTheme.typography.bodyMedium,
//                            color = MaterialTheme.colorScheme.onErrorContainer,
//                            modifier = Modifier.padding(16.dp),
//                            textAlign = TextAlign.Center
//                        )
//                    }
//                }
//            }
//        }
//    }
//}