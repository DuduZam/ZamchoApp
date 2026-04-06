//package com.dutech.kioskoauthmanager.presentation.Inventario.Categoria
//
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import androidx.navigation.NavController
//import com.dutech.kioskoauthmanager.domain.model.Categoria
//import com.dutech.kioskoauthmanager.ui.navigation.Pantallas
//
///**
// * Pantalla que lista todas las categorías.
// *
// * Muestra:
// * - Lista de categorías ordenadas alfabéticamente
// * - Botón flotante para crear nueva categoría
// * - Click en categoría para editarla
// * - Swipe o menú para eliminar
// *
// * @param navController Controlador de navegación
// * @param viewModel ViewModel que maneja la lógica
// * @param idDueno ID del dueño actual
// */
//@Composable
//fun ListarCategoriasScreen(
//    navController: NavController,
//    viewModel: CategoriaViewModel,
//    idDueno: Int
//) {
//    // Colectamos el estado de la lista
//    val estadoLista by viewModel.estadoLista.collectAsState()
//    val estadoOperacion by viewModel.estadoOperacion.collectAsState()
//
//    // Estado para el diálogo de confirmación de eliminación
//    var categoriaAEliminar by remember { mutableStateOf<Categoria?>(null) }
//
//    // Snackbar para mensajes
//    val snackbarHostState = remember { SnackbarHostState() }
//
//    // Cargamos las categorías al iniciar
//    LaunchedEffect(Unit) {
//        viewModel.cargarCategorias()
//    }
//
//    // Mostramos mensaje cuando una operación es exitosa
//    LaunchedEffect(estadoOperacion) {
//        when (estadoOperacion) {
//            is EstadoOperacion.Exitoso -> {
//                snackbarHostState.showSnackbar(
//                    message = "Operación exitosa",
//                    duration = SnackbarDuration.Short
//                )
//                viewModel.resetearEstadoOperacion()
//            }
//            is EstadoOperacion.Error -> {
//                snackbarHostState.showSnackbar(
//                    message = (estadoOperacion as EstadoOperacion.Error).mensaje,
//                    duration = SnackbarDuration.Long
//                )
//            }
//            else -> {}
//        }
//    }
//
//    Scaffold(
//        snackbarHost = { SnackbarHost(snackbarHostState) },
//        floatingActionButton = {
//            // Botón flotante para crear nueva categoría
//            FloatingActionButton(
//                onClick = {
//                    navController.navigate(Pantallas.GrafoInventario.CrearCategoria.ruta)
//                }
//            ) {
//                Icon(Icons.Default.Add, contentDescription = "Crear categoría")
//            }
//        }
//    ) { paddingValues ->
//
//        when (val estado = estadoLista) {
//            is EstadoLista.Inicial -> {
//                Box(
//                    modifier = Modifier
//                        .fillMaxSize()
//                        .padding(paddingValues),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text("Preparando lista...")
//                }
//            }
//
//            is EstadoLista.Cargando -> {
//                ContenidoCargando(modifier = Modifier.padding(paddingValues))
//            }
//
//            is EstadoLista.Exitoso -> {
//                ContenidoLista(
//                    categorias = estado.categorias,
//                    alClickCategoria = { categoria ->
//                        navController.navigate(
//                            Pantallas.GrafoInventario.ModificarCategoria.crearRuta(categoria.idCategoria)
//                        )
//                    },
//                    alEliminarCategoria = { categoria ->
//                        categoriaAEliminar = categoria
//                    },
//                    modifier = Modifier.padding(paddingValues)
//                )
//            }
//
//            is EstadoLista.Error -> {
//                ContenidoError(
//                    mensaje = estado.mensaje,
//                    alReintentar = { viewModel.recargarCategorias() },
//                    modifier = Modifier.padding(paddingValues)
//                )
//            }
//        }
//    }
//
//    // Diálogo de confirmación para eliminar
//    categoriaAEliminar?.let { categoria ->
//        AlertDialog(
//            onDismissRequest = { categoriaAEliminar = null },
//            title = { Text("Eliminar Categoría") },
//            text = { Text("¿Estás seguro de que deseas eliminar la categoría \"${categoria.nombre}\"?") },
//            confirmButton = {
//                TextButton(
//                    onClick = {
//                        viewModel.eliminarCategoria(categoria.idCategoria, idDueno)
//                        categoriaAEliminar = null
//                    }
//                ) {
//                    Text("Eliminar")
//                }
//            },
//            dismissButton = {
//                TextButton(onClick = { categoriaAEliminar = null }) {
//                    Text("Cancelar")
//                }
//            }
//        )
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
//        Column(
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.spacedBy(16.dp)
//        ) {
//            CircularProgressIndicator()
//            Text("Cargando categorías...")
//        }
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
//            modifier = Modifier.padding(32.dp),
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.spacedBy(16.dp)
//        ) {
//            Icon(
//                imageVector = Icons.Default.Warning,
//                contentDescription = "Error",
//                modifier = Modifier.size(64.dp),
//                tint = MaterialTheme.colorScheme.error
//            )
//            Text(
//                text = "Error al cargar categorías",
//                style = MaterialTheme.typography.titleLarge,
//                color = MaterialTheme.colorScheme.error
//            )
//            Text(
//                text = mensaje,
//                style = MaterialTheme.typography.bodyMedium,
//                textAlign = TextAlign.Center
//            )
//            Button(onClick = alReintentar) {
//                Icon(Icons.Default.Refresh, null)
//                Spacer(Modifier.width(8.dp))
//                Text("Reintentar")
//            }
//        }
//    }
//}
//
///**
// * Componente de lista de categorías.
// */
//@Composable
//private fun ContenidoLista(
//    categorias: List<Categoria>,
//    alClickCategoria: (Categoria) -> Unit,
//    alEliminarCategoria: (Categoria) -> Unit,
//    modifier: Modifier = Modifier
//) {
//    if (categorias.isEmpty()) {
//        // Lista vacía
//        Box(
//            modifier = modifier.fillMaxSize(),
//            contentAlignment = Alignment.Center
//        ) {
//            Column(
//                horizontalAlignment = Alignment.CenterHorizontally,
//                verticalArrangement = Arrangement.spacedBy(16.dp)
//            ) {
//                Icon(
//                    imageVector = Icons.Default.ShoppingCart,
//                    contentDescription = null,
//                    modifier = Modifier.size(64.dp),
//                    tint = MaterialTheme.colorScheme.onSurfaceVariant
//                )
//                Text(
//                    text = "No hay categorías",
//                    style = MaterialTheme.typography.titleLarge
//                )
//                Text(
//                    text = "Presiona el botón + para crear una",
//                    style = MaterialTheme.typography.bodyMedium,
//                    color = MaterialTheme.colorScheme.onSurfaceVariant
//                )
//            }
//        }
//    } else {
//        // Lista con categorías
//        LazyColumn(
//            modifier = modifier.fillMaxSize(),
//            contentPadding = PaddingValues(16.dp),
//            verticalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//            items(categorias) { categoria ->
//                CategoriaItem(
//                    categoria = categoria,
//                    alClick = { alClickCategoria(categoria) },
//                    alEliminar = { alEliminarCategoria(categoria) }
//                )
//            }
//        }
//    }
//}
//
///**
// * Componente de item de categoría.
// */
//@Composable
//private fun CategoriaItem(
//    categoria: Categoria,
//    alClick: () -> Unit,
//    alEliminar: () -> Unit
//) {
//    Card(
//        modifier = Modifier
//            .fillMaxWidth()
//            .clickable(onClick = alClick)
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            // Icono
//            Icon(
//                imageVector = Icons.Default.Label,
//                contentDescription = null,
//                tint = MaterialTheme.colorScheme.primary,
//                modifier = Modifier.size(40.dp)
//            )
//
//            Spacer(Modifier.width(16.dp))
//
//            // Nombre
//            Text(
//                text = categoria.nombre,
//                style = MaterialTheme.typography.titleMedium,
//                modifier = Modifier.weight(1f)
//            )
//
//            // Botón eliminar
//            IconButton(onClick = alEliminar) {
//                Icon(
//                    imageVector = Icons.Default.Delete,
//                    contentDescription = "Eliminar",
//                    tint = MaterialTheme.colorScheme.error
//                )
//            }
//        }
//    }
//}