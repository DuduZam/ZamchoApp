package com.dutech.kioskoauthmanager.presentation.perfil.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.dutech.kioskoauthmanager.domain.model.Dueno
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.graphics.vector.ImageVector
import com.dutech.kioskoauthmanager.presentation.perfil.deleteprofile.DeleteProfileViewModel
import com.dutech.kioskoauthmanager.presentation.perfil.deleteprofile.EstadoEliminacion
import com.dutech.kioskoauthmanager.ui.components.ClickableImageWithExpansion
import com.dutech.kioskoauthmanager.ui.navigation.Pantallas
import com.dutech.kioskoauthmanager.R

/**
 * Pantalla de Perfil (Detalles del Perfil).
 *
 * Muestra todos los datos completos del dueño:
 * - Foto de perfil
 * - Nombres y apellidos
 * - Apodo
 * - Correo
 * - Fechas de creación y modificación
 *
 * @param navController Controlador de navegación
 * @param viewModel ViewModel que maneja la lógica de la pantalla
 * @param idDueno ID del dueño a mostrar
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel,
    deleteViewModel: DeleteProfileViewModel, // ViewModel de eliminación
    idDueno: Int
) {
    // Colectamos el estado del perfil del ViewModel
    val estadoPerfil by viewModel.estadoPerfil.collectAsState()

    // Colectamos los estados del ViewModel de eliminación
    val estadoEliminacion by deleteViewModel.estadoEliminacion.collectAsState()
    val mostrarDialogo by deleteViewModel.mostrarDialogoConfirmacion.collectAsState()

    // ==================== Manejo de Efectos de Eliminación (Navegación) ====================
    // Reacciona cuando el estado de eliminación es Exitoso
    LaunchedEffect(estadoEliminacion) {
        if (estadoEliminacion is EstadoEliminacion.Exitoso) {
            // 1. Navegar a la pantalla de inicio/login (Pantallas.Inicio es un ejemplo)
            navController.navigate(Pantallas.GrafoAutenticacion.Raiz) {
                // Limpia la pila de navegación para que el usuario no pueda volver al perfil
                popUpTo(navController.graph.id) { inclusive = true }
            }
            // 2. Opcional: Mostrar un Toast/Snackbar con el mensaje de éxito
            // 3. Resetear el estado para que la navegación no se repita en recomposiciones
            deleteViewModel.resetearEstado()
        }
    }

    // Efecto que se ejecuta cuando se crea la pantalla
    // Carga los datos del dueño automáticamente
    LaunchedEffect(idDueno) {
        viewModel.cargarDatosDueno(idDueno)
    }

    // Contenido según el estado
    when (val estado = estadoPerfil) {
        is EstadoPerfil.Inicial -> {
            // Estado inicial (no debería mostrarse porque cargamos automáticamente)
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Preparando perfil...")
            }
        }

        is EstadoPerfil.Cargando -> {
            // Mostramos indicador de carga
            ContenidoCargando()
        }

        is EstadoPerfil.Exitoso -> {
            // Mostramos los datos del perfil
            ContenidoPerfil(
                dueno = estado.dueno,
                navController = navController,
                onEliminarClick = { deleteViewModel.onEliminarPerfilClick() }
            )
        }

        is EstadoPerfil.Error -> {
            // Mostramos el error con opción de reintentar
            ContenidoError(
                mensaje = estado.mensaje,
                alReintentar = { viewModel.recargarDatos(idDueno) }
            )
        }
    }// Fin when

    // ==================== AlertDialog de Confirmación ====================
    if (mostrarDialogo) {

        // Obtenemos el ID del dueño del estado Exitoso (asumiendo que solo se llega aquí
        // si el perfil se cargó correctamente y existe)
        val duenoId = (estadoPerfil as? EstadoPerfil.Exitoso)?.dueno?.idDueno ?: return

        AlertDialog(
            // Al presionar fuera del diálogo o el botón 'Atrás', se cancela
            onDismissRequest = { deleteViewModel.cancelarEliminacion() },

            // Botón de Confirmación (Eliminar)
            confirmButton = {
                Button(
                    onClick = {
                        deleteViewModel.eliminarDuenoConfirmado(duenoId)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    // También podrías mostrar un CircularProgressIndicator aquí si el
                    // estado de eliminación es Cargando, pero por simplicidad lo omitimos.
                    Text("Sí, Eliminar")
                }
            },

            // Botón de Cancelación
            dismissButton = {
                OutlinedButton(onClick = { deleteViewModel.cancelarEliminacion() }) {
                    Text("Cancelar")
                }
            },
            icon = { Icon(Icons.Default.Warning, contentDescription = "Advertencia") },
            title = { Text(text = "Confirmar Eliminación") },
            text = { Text(text = "¿Estás seguro de que deseas eliminar permanentemente tu perfil? Esta acción es **irreversible** y cerrará tu sesión.") }
        )
    }

    // Opcional: Mostrar un diálogo de error de eliminación si el estado es Error
    if (estadoEliminacion is EstadoEliminacion.Error) {
        // Puedes usar otro AlertDialog o un Snackbar para mostrar el error.
        // Después de mostrar, llama a deleteViewModel.resetearEstado()
    }
}

/**
 * Componente que muestra el indicador de carga.
 */
@Composable
private fun ContenidoCargando(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator()
            Text(
                text = "Cargando perfil...",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

/**
 * Componente que muestra el mensaje de error con botón de reintentar.
 */
@Composable
private fun ContenidoError(
    mensaje: String,
    alReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Error",
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.error
            )

            Text(
                text = "Error al cargar el perfil",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.error
            )

            Text(
                text = mensaje,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            Button(onClick = alReintentar) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reintentar")
            }
        }
    }
}

/**
 * Componente que muestra los datos completos del perfil.
 */
@Composable
private fun ContenidoPerfil(
    dueno: Dueno,
    navController: NavController,
    onEliminarClick: () -> Unit, // <--- ¡Nuevo callback!
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // ==================== FOTO DE PERFIL ====================
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            // 1. Creamos la instancia una sola vez
            val fotoPerfilUrl = dueno.obtenerFotoUrlCompleta()
            val miImageRequest = ImageRequest.Builder(LocalContext.current)
                .data(fotoPerfilUrl)
                .error(R.drawable.default_dueno)
                .fallback(R.drawable.default_dueno)
                .crossfade(true)
                .build()

            // 2. Reutilizamos la misma instancia en ambos lugares
            ClickableImageWithExpansion(
                imageUrl = fotoPerfilUrl ?: "",
                imageRequest = miImageRequest, // <--- Reutilizado
                contentDescription = "Foto de perfil de ${dueno.obtenerNombreCompleto()}",
            ) { onClick ->
                AsyncImage(
                    model = miImageRequest, // <--- Reutilizado
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(enabled = fotoPerfilUrl != null, onClick = onClick),
                    contentScale = ContentScale.Crop
                )
            }
//            if (dueno.tieneFotoPerfil()) {
//                // Construimos la URL completa agregando el protocolo HTTP
//                val fotoPerfilUrl = dueno.obtenerFotoUrlCompleta()
//
//                // Variable para recordar si la carga de la imagen falló
//                var haFalladoLaCarga by remember { mutableStateOf(false) }
//
//                // Construcción de ImageRequest fuera del componente de expansión para la foto normal
//                val imageRequest = ImageRequest.Builder(LocalContext.current)
//                    .data(fotoPerfilUrl)
//                    .crossfade(true)
//                    .listener(onError = { _, _ ->
//                        haFalladoLaCarga = true
//                    })
//                    .build()
//
//                // Si la carga aún no ha fallado, intentamos mostrar la imagen.
//                if (!haFalladoLaCarga) {
//                    // Usamos el componente reutilizable
//                    ClickableImageWithExpansion(
//                        imageUrl = fotoPerfilUrl!!, // Asegúrate de que fotoPerfilUrl no sea nulo
//                        imageRequest = imageRequest, // Usamos el ImageRequest ya creado
//                        contentDescription = "Foto de perfil de ${dueno.obtenerNombreCompleto()}",
//                    ) { onClick -> // 'onClick' es la lambda que ejecuta la expansión
//                        AsyncImage(
//                            model = imageRequest, // Usamos el ImageRequest ya creado
//                            contentDescription = "Foto de perfil",
//                            modifier = Modifier
//                                .fillMaxSize()
//                                .clickable(onClick = onClick), // <--- ¡Aplica el clickable aquí!
//                            contentScale = ContentScale.Crop // Asegura que la imagen completa sea visible
//                        )
//                    }
//                }
//
//                // Si la carga falló, mostramos el icono de error.
//                // Esto también cubre el caso donde inicialmente no hay foto.
//                // Combinamos la lógica para simplificar.
//                if (haFalladoLaCarga || !dueno.tieneFotoPerfil()) {
//                    Icon(
//                        imageVector = Icons.Default.AccountCircle,
//                        contentDescription = "Error al cargar foto",
//                        modifier = Modifier.size(80.dp),
//                        tint = MaterialTheme.colorScheme.onPrimaryContainer
//                    )
//                }
//            } else {
//                Icon(
//                    imageVector = Icons.Default.AccountCircle,
//                    contentDescription = "Sin foto de perfil",
//                    modifier = Modifier.size(80.dp),
//                    tint = MaterialTheme.colorScheme.onPrimaryContainer
//                )
//            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ==================== NOMBRE COMPLETO ====================

        Text(
            text = dueno.obtenerNombreCompleto(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        // ==================== APODO ====================

        if (!dueno.apodo.isNullOrBlank()) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Text(
                    text = "@${dueno.apodo}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Divider()

        // ==================== INFORMACIÓN DETALLADA ====================

        // Primer Nombre
        CampoInformacion(
            icono = Icons.Default.Person,
            etiqueta = "Primer Nombre",
            valor = dueno.primerNombre
        )

        // Segundo Nombre (si existe)
        if (!dueno.segundoNombre.isNullOrBlank()) {
            CampoInformacion(
                icono = Icons.Default.Person,
                etiqueta = "Segundo Nombre",
                valor = dueno.segundoNombre
            )
        }

        // Primer Apellido
        CampoInformacion(
            icono = Icons.Default.Person,
            etiqueta = "Primer Apellido",
            valor = dueno.primerApellido
        )

        // Segundo Apellido
        CampoInformacion(
            icono = Icons.Default.Person,
            etiqueta = "Segundo Apellido",
            valor = dueno.segundoApellido
        )

        Divider()

        // Correo
        CampoInformacion(
            icono = Icons.Default.Email,
            etiqueta = "Correo Electrónico",
            valor = dueno.correo
        )

        Divider()

        // Fecha de Creación
        CampoInformacion(
            icono = Icons.Default.DateRange,
            etiqueta = "Fecha de Registro",
            valor = formatearFecha(dueno.fechaCreacion)
        )

        // Fecha de Modificación (si existe)
        if (!dueno.fechaModificacion.isNullOrBlank()) {
            CampoInformacion(
                icono = Icons.Default.DateRange,
                etiqueta = "Última Modificación",
                valor = formatearFecha(dueno.fechaModificacion)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ==================== BOTÓN MODIFICAR PERFIL ====================

        // TODO: Implementar navegación a Modificar Perfil
        OutlinedButton(
            onClick = {
                // Navegamos a la pantalla de modificar perfil
                navController.navigate(Pantallas.GrafoPerfil.ModificarPerfil.ruta) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Modificar Perfil")
        }

        // ==================== BOTÓN ELIMINAR PERFIL ====================

        OutlinedButton(
            onClick = onEliminarClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.error // Texto rojo
            )
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error // Icono rojo
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Eliminar Perfil",
                color = MaterialTheme.colorScheme.error
            )

        }
    }
}

/**
 * Componente reutilizable para mostrar un campo de información.
 */
@Composable
private fun CampoInformacion(
    icono: ImageVector,
    etiqueta: String,
    valor: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valor,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Función auxiliar para formatear fechas ISO a formato legible.
 */
private fun formatearFecha(fechaISO: String): String {
    return try {
        // Parseamos la fecha ISO
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val date = inputFormat.parse(fechaISO)

        // Formateamos a un formato legible
        val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        outputFormat.format(date!!)
    } catch (e: Exception) {
        // Si hay error al parsear, retornamos la fecha original
        fechaISO
    }
}