package com.dutech.kioskoauthmanager.presentation.autenticacion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dutech.kioskoauthmanager.R // Asegúrate de que esta importación coincida con tu paquete de recursos

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    alLoginExitoso: () -> Unit
) {
    // =======================================================================
    // NO MODIFICADO: Bloque de estados y efectos requerido
    // =======================================================================
    // Colectamos los estados del ViewModel como States de Compose
    // Cada vez que estos valores cambien, la UI se recompondrá automáticamente
    val correo by viewModel.correo.collectAsState()
    val contrasena by viewModel.contrasena.collectAsState()
    val contrasenaVisible by viewModel.contrasenaVisible.collectAsState()
    val estadoLogin by viewModel.estadoLogin.collectAsState()

    // Efecto que observa el estado del login para navegar cuando es exitoso
    LaunchedEffect(estadoLogin) {
        if (estadoLogin is EstadoLogin.Exitoso) {
            // Si el login fue exitoso, ejecutamos el callback de navegación
            alLoginExitoso()
        }
    }
    // =======================================================================

    val focusManager = LocalFocusManager.current
    val isErrorState = estadoLogin is EstadoLogin.Error

    // =======================================================================
    // MAGIA UI/UX: Colores de Inputs sobre fondo Violeta
    // =======================================================================
    val inputColorsOnPrimary = OutlinedTextFieldDefaults.colors(
        // El input será un bloque blanco sólido (Surface) para máxima legibilidad
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        errorContainerColor = MaterialTheme.colorScheme.surface,

        // Sin bordes cuando no está enfocado para un look muy limpio
        focusedBorderColor = Color.Transparent,
        unfocusedBorderColor = Color.Transparent,
        errorBorderColor = MaterialTheme.colorScheme.error,

        // Textos oscuros nativos del surface
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,

        // Íconos violetas para conectar visualmente el input con el fondo de la pantalla
        focusedLeadingIconColor = MaterialTheme.colorScheme.tertiary,
        unfocusedLeadingIconColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f),
        focusedTrailingIconColor = MaterialTheme.colorScheme.tertiary,
        unfocusedTrailingIconColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f),

        // Labels
        focusedLabelColor = MaterialTheme.colorScheme.tertiary, // Colores del texto
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), // Opacidad para contraste
        errorLabelColor = MaterialTheme.colorScheme.error,

        cursorColor = MaterialTheme.colorScheme.tertiary // Colores del cursor en el input
    )

    // Surface garantiza el fondo del color solicitado y es más ligero que Scaffold si no usamos barras
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        color = MaterialTheme.colorScheme.primary
    ) {
        // Column centralizada con scroll para soportar pantallas pequeñas y el teclado
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding() // Respeta la barra de estado y navegación
                .imePadding() // Empuja el contenido cuando el teclado se abre
                .padding(horizontal = 32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Spacer(modifier = Modifier.height(48.dp))

            // ==================== LOGO DE LA EMPRESA ====================
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo de la empresa",
                modifier = Modifier
                    .size(350.dp)
                    .padding(bottom = 10.dp)
            )

            // ==================== TEXTOS DE BIENVENIDA ====================
            Text(
                text = "¡Hola de nuevo!",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                // Usamos OnPrimary (Blanco) porque el fondo es Primary (Violeta)
                color = MaterialTheme.colorScheme.onSecondary,
//                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))

            // ==================== CAMPO DE CORREO ====================
            OutlinedTextField(
                value = correo,
                onValueChange = {
                    viewModel.actualizarCorreo(it)
                    if (isErrorState) viewModel.resetearEstado()
                },
                label = { Text("Correo electrónico") },
                placeholder = { Text("ejemplo@correo.com") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Ícono de correo",
                        //tint = MaterialTheme.colorScheme.primary
                    )
                },
                singleLine = true,
                isError = isErrorState,
                shape = RoundedCornerShape(16.dp), // Bordes modernos
                colors = inputColorsOnPrimary,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                modifier = Modifier.fillMaxWidth(),
                enabled = estadoLogin !is EstadoLogin.Cargando
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ==================== CAMPO DE CONTRASEÑA ====================
            OutlinedTextField(
                value = contrasena,
                onValueChange = {
                    viewModel.actualizarContrasena(it)
                    if (isErrorState) viewModel.resetearEstado()
                },
                label = { Text("Contraseña") },
                placeholder = { Text("Tu contraseña") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Ícono de contraseña",
                        //tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { viewModel.alternarVisibilidadContrasena() }) {
                        Icon(
                            imageVector = if (contrasenaVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (contrasenaVisible) "Ocultar contraseña" else "Mostrar contraseña",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                visualTransformation = if (contrasenaVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                isError = isErrorState,
                shape = RoundedCornerShape(16.dp),
                colors = inputColorsOnPrimary,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        if (correo.isNotBlank() && contrasena.isNotBlank()) {
                            viewModel.ejecutarLogin()
                        }
                    }
                ),
                modifier = Modifier.fillMaxWidth(),
                enabled = estadoLogin !is EstadoLogin.Cargando
            )

            // ==================== MENSAJE DE ERROR ANIMADO ====================
            // AnimatedVisibility le da un toque premium sin sacrificar rendimiento
            AnimatedVisibility(
                visible = isErrorState,
                enter = fadeIn(tween(300)) + expandVertically(tween(300)),
                exit = fadeOut(tween(300)) + shrinkVertically(tween(300))
            ) {
                // El rojo oscuro no se lee bien sobre Violeta.
                // UX PRO: Encapsulamos el error en una pequeña burbuja roja con texto blanco.
                Surface(
                    color = MaterialTheme.colorScheme.error,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    Text(
                        text = if (isErrorState) (estadoLogin as EstadoLogin.Error).mensaje else "",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onError, // Blanco sobre rojo
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ==================== BOTÓN DE LOGIN ====================
            Button(
                onClick = {
                    focusManager.clearFocus()
                    viewModel.ejecutarLogin()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp), // Combinando con el Textfield
                enabled = estadoLogin !is EstadoLogin.Cargando && correo.isNotBlank() && contrasena.isNotBlank(),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    // 🔥 ACELERADOR UX: Usamos el Golden Mustard (Tertiary)
                    // Atrae inmediatamente el ojo del usuario contrastando el fondo Violeta
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,

                    disabledContainerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
                    disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f)
                )
            ) {
                if (estadoLogin is EstadoLogin.Cargando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Iniciar Sesión",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}
