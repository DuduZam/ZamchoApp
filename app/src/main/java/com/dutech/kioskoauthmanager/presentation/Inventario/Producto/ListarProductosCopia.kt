//package com.dutech.kioskoauthmanager.presentation.Inventario.Producto
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.lifecycle.viewmodel.compose.viewModel
//import coil.compose.AsyncImage
//import com.dutech.kioskoauthmanager.di.RepositoryProvider
//import com.dutech.kioskoauthmanager.domain.model.Producto
//import com.dutech.kioskoauthmanager.R
//
///**
// * Pantalla para listar todos los productos visibles.
// *
// * Esta pantalla muestra una lista de productos con:
// * - Foto del producto (si existe)
// * - Nombre del producto
// * - Precio del producto
// * - Estado de visibilidad
// * - Acciones: Cambiar visibilidad, Editar, Eliminar
// *
// * Composable siguiendo Material 3 Expressive Design System.
// *
// * @param idDueno ID del dueño actual (para las operaciones)
// * @param onNavigateToCrear Callback para navegar a la pantalla de crear producto
// * @param onNavigateToEditar Callback para navegar a la pantalla de editar producto
// */
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun ListarProductosScreen(
//    idDueno: Int,
//    onNavigateToCrear: () -> Unit,
//    onNavigateToEditar: (Producto) -> Unit,
//) {
//    // ==================== OBTENER INSTANCIA DE REPOSITORY PROVIDER ====================
//
//    // Obtenemos el contexto actual
//    val context = LocalContext.current
//
//    // Obtenemos la instancia singleton del RepositoryProvider
//    val repositoryProvider = remember { RepositoryProvider.getInstance(context) }
//
//    // Creamos el ViewModel usando la factory del repositoryProvider
//    val viewModel: ProductoViewModel = viewModel(
//        factory = repositoryProvider.productoViewModelFactory()
//    )
//    // ==================== ESTADOS ====================
//
//    // Observamos el estado de la lista
//    val estadoLista by viewModel.estadoLista.collectAsState()
//
//    // Observamos el estado de las operaciones
//    val estadoOperacion by viewModel.estadoOperacion.collectAsState()
//
//    // Estado para el diálogo de confirmación de eliminación
//    var productoAEliminar by remember { mutableStateOf<Producto?>(null) }
//
//    // Estado para mostrar mensajes Snackbar
//    val snackbarHostState = remember { SnackbarHostState() }
//
//    // ==================== EFECTOS ====================
//
//    // Cargamos los productos al entrar a la pantalla
//    LaunchedEffect(Unit) {
//        viewModel.cargarProductos()
//    }
//
//    // Mostramos mensajes según el estado de las operaciones
//    LaunchedEffect(estadoOperacion) {
//        when (estadoOperacion) {
//            is EstadoOperacion.Exitoso -> {
//                snackbarHostState.showSnackbar("Operación exitosa")
//                viewModel.resetearEstadoOperacion()
//            }
//            is EstadoOperacion.Error -> {
//                val mensaje = (estadoOperacion as EstadoOperacion.Error).mensaje
//                snackbarHostState.showSnackbar(mensaje)
//                viewModel.resetearEstadoOperacion()
//            }
//            else -> { /* No hacer nada */ }
//        }
//    }
//
//    // ==================== UI ====================
//
//    Scaffold(
//        // TopBar Aburrido, eliminamos
////        topBar = {
////            TopAppBar(
////                title = { Text("Productos") },
////                colors = TopAppBarDefaults.topAppBarColors(
////                    containerColor = MaterialTheme.colorScheme.primaryContainer,
////                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
////                )
////            )
////        },
//        floatingActionButton = {
//            FloatingActionButton(
//                onClick = onNavigateToCrear,
//                containerColor = MaterialTheme.colorScheme.primary
//            ) {
//                Icon(
//                    imageVector = Icons.Default.Add,
//                    contentDescription = "Crear producto"
//                )
//            }
//        },
//        snackbarHost = { SnackbarHost(snackbarHostState) }
//    ) { paddingValues ->
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(paddingValues)
//        ) {
//            when (estadoLista) {
//                // Estado inicial
//                is EstadoLista.Inicial -> {
//                    CircularProgressIndicator(
//                        modifier = Modifier.align(Alignment.Center)
//                    )
//                }
//
//                // Cargando datos
//                is EstadoLista.Cargando -> {
//                    CircularProgressIndicator(
//                        modifier = Modifier.align(Alignment.Center)
//                    )
//                }
//
//                // Datos cargados exitosamente
//                is EstadoLista.Exitoso -> {
//                    val productos = (estadoLista as EstadoLista.Exitoso).productos
//
//                    if (productos.isEmpty()) {
//                        // No hay productos
//                        Column(
//                            modifier = Modifier
//                                .fillMaxSize()
//                                .padding(16.dp),
//                            horizontalAlignment = Alignment.CenterHorizontally,
//                            verticalArrangement = Arrangement.Center
//                        ) {
//                            Icon(
//                                imageVector = Icons.Default.ShoppingCart,
//                                contentDescription = null,
//                                modifier = Modifier.size(64.dp),
//                                tint = MaterialTheme.colorScheme.outline
//                            )
//                            Spacer(modifier = Modifier.height(16.dp))
//                            Text(
//                                text = "No hay productos registrados",
//                                style = MaterialTheme.typography.titleMedium,
//                                color = MaterialTheme.colorScheme.onSurfaceVariant
//                            )
//                            Spacer(modifier = Modifier.height(8.dp))
//                            Text(
//                                text = "Presiona el botón + para crear uno",
//                                style = MaterialTheme.typography.bodyMedium,
//                                color = MaterialTheme.colorScheme.onSurfaceVariant
//                            )
//                        }
//                    } else {
//                        // Mostramos la lista de productos
//                        LazyColumn(
//                            modifier = Modifier.fillMaxSize(),
//                            contentPadding = PaddingValues(16.dp),
//                            verticalArrangement = Arrangement.spacedBy(12.dp)
//                        ) {
//                            items(productos) { producto ->
//                                ProductoCard(
//                                    producto = producto,
//                                    onCambiarVisibilidad = {
//                                        viewModel.cambiarVisibilidadProducto(
//                                            idProducto = producto.idProducto,
//                                            idDueno = idDueno
//                                        )
//                                    },
//                                    onEditar = { onNavigateToEditar(producto) },
//                                    onEliminar = { productoAEliminar = producto }
//                                )
//                            }
//                        }
//                    }
//                }
//
//                // Error al cargar
//                is EstadoLista.Error -> {
//                    val mensaje = (estadoLista as EstadoLista.Error).mensaje
//
//                    Column(
//                        modifier = Modifier
//                            .fillMaxSize()
//                            .padding(16.dp),
//                        horizontalAlignment = Alignment.CenterHorizontally,
//                        verticalArrangement = Arrangement.Center
//                    ) {
//                        Icon(
//                            imageVector = Icons.Default.Warning,
//                            contentDescription = null,
//                            modifier = Modifier.size(64.dp),
//                            tint = MaterialTheme.colorScheme.error
//                        )
//                        Spacer(modifier = Modifier.height(16.dp))
//                        Text(
//                            text = "Error al cargar productos",
//                            style = MaterialTheme.typography.titleMedium,
//                            color = MaterialTheme.colorScheme.error
//                        )
//                        Spacer(modifier = Modifier.height(8.dp))
//                        Text(
//                            text = mensaje,
//                            style = MaterialTheme.typography.bodyMedium,
//                            color = MaterialTheme.colorScheme.onSurfaceVariant
//                        )
//                        Spacer(modifier = Modifier.height(16.dp))
//                        Button(onClick = { viewModel.recargarProductos() }) {
//                            Text("Reintentar")
//                        }
//                    }
//                }
//            }
//        }
//    }
//
//    // ==================== DIÁLOGO DE CONFIRMACIÓN DE ELIMINACIÓN ====================
//
//    productoAEliminar?.let { producto ->
//        AlertDialog(
//            onDismissRequest = { productoAEliminar = null },
//            title = { Text("Eliminar producto") },
//            text = {
//                Text("¿Estás seguro de que deseas eliminar \"${producto.nombre}\"?")
//            },
//            confirmButton = {
//                TextButton(
//                    onClick = {
//                        viewModel.eliminarProducto(
//                            idProducto = producto.idProducto,
//                            idDueno = idDueno
//                        )
//                        productoAEliminar = null
//                    }
//                ) {
//                    Text("Eliminar")
//                }
//            },
//            dismissButton = {
//                TextButton(onClick = { productoAEliminar = null }) {
//                    Text("Cancelar")
//                }
//            }
//        )
//    }
//}
//
///**
// * Card para mostrar la información de un producto.
// *
// * @param producto El producto a mostrar
// * @param onCambiarVisibilidad Callback al cambiar visibilidad
// * @param onEditar Callback al presionar editar
// * @param onEliminar Callback al presionar eliminar
// */
//@Composable
//fun ProductoCard(
//    producto: Producto,
//    onCambiarVisibilidad: () -> Unit,
//    onEditar: () -> Unit,
//    onEliminar: () -> Unit
//) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(12.dp),
//            horizontalArrangement = Arrangement.spacedBy(12.dp)
//        ) {
//            AsyncImage(
//                model = producto.obtenerFotoUrlCompleta() ?: R.drawable.default_product,
//                contentDescription = "Foto de ${producto.nombre}",
//                modifier = Modifier.size(64.dp),
//                contentScale = ContentScale.Crop
//            )
//
//            // Información del producto
//            Column(
//                modifier = Modifier.weight(1f)
//            ) {
//                Text(
//                    text = producto.nombre,
//                    style = MaterialTheme.typography.titleMedium,
//                    fontWeight = FontWeight.Bold
//                )
//                Spacer(modifier = Modifier.height(4.dp))
//                Text(
//                    text = "${producto.precioFormateado()} Bs.",
//                    style = MaterialTheme.typography.bodyLarge,
//                    color = MaterialTheme.colorScheme.primary
//                )
//                Spacer(modifier = Modifier.height(4.dp))
//                Text(
//                    text = if (producto.visible) "Visible" else "Oculto",
//                    style = MaterialTheme.typography.bodySmall,
//                    color = if (producto.visible) {
//                        MaterialTheme.colorScheme.tertiary
//                    } else {
//                        MaterialTheme.colorScheme.outline
//                    }
//                )
//            }
//
//            // Botones de acción
//            Column(
//                horizontalAlignment = Alignment.CenterHorizontally,
//                verticalArrangement = Arrangement.spacedBy(4.dp)
//            ) {
//                IconButton(onClick = onCambiarVisibilidad) {
//                    Icon(
//                        imageVector = if (producto.visible) {
//                            Icons.Default.VisibilityOff
//                        } else {
//                            Icons.Default.Visibility
//                        },
//                        contentDescription = "Cambiar visibilidad"
//                    )
//                }
//                IconButton(onClick = onEditar) {
//                    Icon(
//                        imageVector = Icons.Default.Edit,
//                        contentDescription = "Editar"
//                    )
//                }
//                IconButton(onClick = onEliminar) {
//                    Icon(
//                        imageVector = Icons.Default.Delete,
//                        contentDescription = "Eliminar",
//                        tint = MaterialTheme.colorScheme.error
//                    )
//                }
//            }
//        }
//    }
//}