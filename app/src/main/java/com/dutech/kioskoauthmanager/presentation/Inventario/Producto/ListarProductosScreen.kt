package com.dutech.kioskoauthmanager.presentation.Inventario.Producto

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.dutech.kioskoauthmanager.di.RepositoryProvider
import com.dutech.kioskoauthmanager.domain.model.Producto
import com.dutech.kioskoauthmanager.R

/**
 * Pantalla para listar todos los productos visibles.
 *
 * Esta pantalla muestra una lista de productos con:
 * - Foto del producto (si existe)
 * - Nombre del producto
 * - Precio del producto
 * - Estado de visibilidad
 * - Acciones: Cambiar visibilidad, Editar, Eliminar
 *
 * Composable siguiendo Material 3 Expressive Design System.
 *
 * @param idDueno ID del dueño actual (para las operaciones)
 * @param onNavigateToCrear Callback para navegar a la pantalla de crear producto
 * @param onNavigateToEditar Callback para navegar a la pantalla de editar producto
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListarProductosScreen(
    idDueno: Int,
    onNavigateToCrear: () -> Unit,
    onNavigateToEditar: (Producto) -> Unit,
) {
    // ==================== OBTENER INSTANCIA DE REPOSITORY PROVIDER ====================

    // Obtenemos el contexto actual
    val context = LocalContext.current

    // Obtenemos la instancia singleton del RepositoryProvider
    val repositoryProvider = remember { RepositoryProvider.getInstance(context) }

    // Creamos el ViewModel usando la factory del repositoryProvider
    val viewModel: ProductoViewModel = viewModel(
        factory = repositoryProvider.productoViewModelFactory()
    )
    // ==================== ESTADOS ====================

    // Observamos el estado de la lista
    val estadoLista by viewModel.estadoLista.collectAsState()

    // Observamos el estado de las operaciones
    val estadoOperacion by viewModel.estadoOperacion.collectAsState()

    // Estado para el diálogo de confirmación de eliminación
    var productoAEliminar by remember { mutableStateOf<Producto?>(null) }

    // Estado para mostrar mensajes Snackbar
    val snackbarHostState = remember { SnackbarHostState() }

    // ==================== EFECTOS ====================

    // Cargamos los productos al entrar a la pantalla
    LaunchedEffect(Unit) {
        viewModel.cargarProductos()
    }

    // Mostramos mensajes según el estado de las operaciones
    LaunchedEffect(estadoOperacion) {
        when (estadoOperacion) {
            is EstadoOperacion.Exitoso -> {
                snackbarHostState.showSnackbar("Operación exitosa")
                viewModel.resetearEstadoOperacion()
            }
            is EstadoOperacion.Error -> {
                val mensaje = (estadoOperacion as EstadoOperacion.Error).mensaje
                snackbarHostState.showSnackbar(mensaje)
                viewModel.resetearEstadoOperacion()
            }
            else -> { /* No hacer nada */ }
        }
    }

    // ==================== UI ====================

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCrear,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Crear producto"
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Transición suave entre estados
            Crossfade(
                targetState = estadoLista,
                label = "TransicionEstadoLista"
            ) { estadoActual ->
                when (estadoActual) {
                    is EstadoLista.Inicial, is EstadoLista.Cargando -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }

                    is EstadoLista.Exitoso -> {
                        val productos = estadoActual.productos

                        if (productos.isEmpty()) {
                            EstadoVacioUI()
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 80.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // El uso de 'key' mejora drásticamente el rendimiento en Compose
                                items(
                                    items = productos,
                                    key = { it.idProducto }
                                ) { producto ->
                                    ProductoCard(
                                        producto = producto,
                                        modifier = Modifier.animateItem(), // Animación fluida al eliminar
                                        onCambiarVisibilidad = {
                                            viewModel.cambiarVisibilidadProducto(
                                                idProducto = producto.idProducto,
                                                idDueno = idDueno
                                            )
                                        },
                                        onEditar = { onNavigateToEditar(producto) },
                                        onEliminar = { productoAEliminar = producto }
                                    )
                                }
                            }
                        }
                    }

                    is EstadoLista.Error -> {
                        EstadoErrorUI(
                            mensaje = estadoActual.mensaje,
                            onReintentar = { viewModel.recargarProductos() }
                        )
                    }
                }
            }
        }
    }

    // ==================== DIÁLOGO DE CONFIRMACIÓN ====================

    productoAEliminar?.let { producto ->
        AlertDialog(
            onDismissRequest = { productoAEliminar = null },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Eliminar producto") },
            text = {
                Text(
                    text = "¿Estás seguro de que deseas eliminar \"${producto.nombre}\"? Esta acción no se puede deshacer.",
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarProducto(idProducto = producto.idProducto, idDueno = idDueno)
                        productoAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { productoAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// ==================== COMPONENTES EXTRA UI ====================

@Composable
fun ProductoCard(
    producto: Producto,
    modifier: Modifier = Modifier,
    onCambiarVisibilidad: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Imagen con bordes redondeados
            AsyncImage(
                model = producto.obtenerFotoUrlCompleta() ?: R.drawable.default_product,
                contentDescription = "Foto de ${producto.nombre}",
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant), // Fondo mientras carga
                contentScale = ContentScale.Crop
            )

            // Contenido Principal
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Fila Superior: Nombre y Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = producto.nombre,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    //horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${producto.precioFormateado()} Bs.",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f) // 🔥 ESTO ES LA MAGIA: Ocupa el espacio sobrante y empuja los botones a la derecha
                    )

                    // Fila Inferior: Botones de Acción minimalistas
                    Row(
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onCambiarVisibilidad,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = if (producto.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Visibilidad",
                                tint = if (producto.visible) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        IconButton(
                            onClick = onEditar,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        IconButton(
                            onClick = onEliminar,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EstadoVacioUI() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(100.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = null,
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxSize(),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Tu inventario está vacío",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Comienza agregando productos usando el botón flotante.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun EstadoErrorUI(mensaje: String, onReintentar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.size(100.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxSize(),
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Ocurrió un problema",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onReintentar,
            contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp)
        ) {
            Text("Reintentar")
        }
    }
}