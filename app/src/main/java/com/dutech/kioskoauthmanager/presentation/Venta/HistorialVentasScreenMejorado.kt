//package com.dutech.kioskoauthmanager.presentation.Venta
//
//import androidx.compose.animation.animateColorAsState
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.lifecycle.viewmodel.compose.viewModel
//import androidx.navigation.NavController
//import com.dutech.kioskoauthmanager.di.RepositoryProvider
//import com.dutech.kioskoauthmanager.domain.model.ColorEstadoVenta
//import com.dutech.kioskoauthmanager.domain.model.EstadoVenta
//import com.dutech.kioskoauthmanager.domain.model.Venta
//import com.dutech.kioskoauthmanager.ui.navigation.Pantallas
//
///**
// * Pantalla de historial de ventas del día.
// *
// * Muestra:
// * - Lista de ventas del día actual
// * - Filtros por estado
// * - Botón para cambiar estado de venta
// * - Navegación a detalles de venta
// * - FAB para registrar nueva venta
// *
// * @param navController Controlador de navegación
// * @param idDueno ID del dueño actual
// */
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun HistorialVentasScreen(
//    navController: NavController,
//    idDueno: Int
//) {
//    // ==================== SETUP DE VIEWMODEL ====================
//
//    val context = LocalContext.current
//    val repositoryProvider = remember { RepositoryProvider.getInstance(context) }
//
//    val viewModel: VentaViewModel = viewModel(
//        factory = repositoryProvider.ventaViewModelFactory()
//    )
//
//    // ==================== ESTADOS ====================
//
//    val estadoLista by viewModel.estadoLista.collectAsState()
//    val estadoOperacion by viewModel.estadoOperacion.collectAsState()
//    val fechaSeleccionada by viewModel.fechaSeleccionada.collectAsState()
//
//    // val fechaSeleccionadaLegible by viewModel.fechaSeleccionadaLegible.collectAsState()
//
//    val snackbarHostState = remember { SnackbarHostState() }
//
//    // Estado para el diálogo de cambio de estado
//
//    // var ventaSeleccionada by remember { mutableStateOf<Venta?>(null) }  UTITA
//    // var mostrarDialogoCambioEstado by remember { mutableStateOf(false) }  UTITA
//
//    // ==================== EFECTOS ====================
//
//    LaunchedEffect(Unit) {
//        viewModel.cargarVentasHoy()
//    }
//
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
//            else -> {}
//        }
//    }
//
//    // ==================== UI ====================
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = {
//                    Column {
//                        Text("Historial de Ventas")
//                        Text(
//                            text = viewModel.fechaSeleccionadaLegible,
//                            // text = fechaSeleccionada,
//                            style = MaterialTheme.typography.bodySmall
//                        )
//                    }
//                },
//                actions = {
//                    IconButton(onClick = { viewModel.recargarVentas() }) {
//                        Icon(Icons.Default.Refresh, "Recargar")
//                    }
//                },
//                colors = TopAppBarDefaults.topAppBarColors(
//                    containerColor = MaterialTheme.colorScheme.primaryContainer,
//                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
//                )
//            )
//        },
//        floatingActionButton = {
//            FloatingActionButton(
//                onClick = {
//                    navController.navigate(Pantallas.GrafoVentas.RegistrarVenta.ruta)
//                }
//            ) {
//                Icon(Icons.Default.Add, "Nueva venta")
//            }
//        },
//        snackbarHost = { SnackbarHost(snackbarHostState) }
//    ) { paddingValues ->
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(paddingValues)
//        ) {
//            when (val estado = estadoLista) {
//                is EstadoLista.Inicial -> {
//                    CircularProgressIndicator(
//                        modifier = Modifier.align(Alignment.Center)
//                    )
//                }
//
//                is EstadoLista.Cargando -> {
//                    CircularProgressIndicator(
//                        modifier = Modifier.align(Alignment.Center)
//                    )
//                }
//
//                is EstadoLista.Exitoso -> {
//                    val ventas = estado.ventas
//
//                    if (ventas.isEmpty()) {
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
//                                text = "No hay ventas registradas hoy",
//                                style = MaterialTheme.typography.titleMedium
//                            )
//                            Spacer(modifier = Modifier.height(8.dp))
//                            Text(
//                                text = "Presiona + para registrar una venta",
//                                style = MaterialTheme.typography.bodyMedium,
//                                color = MaterialTheme.colorScheme.onSurfaceVariant
//                            )
//                        }
//                    } else {
//                        LazyColumn(
//                            modifier = Modifier.fillMaxSize(),
//                            contentPadding = PaddingValues(16.dp),
//                            verticalArrangement = Arrangement.spacedBy(12.dp)
//                        ) {
//                            // Resumen del día
//                            item {
//                                ResumenDiaCard(ventas)
//                            }
//
//                            // Lista de ventas
//                            items(ventas, key = { it.idVenta }) { venta ->
//                                VentaCard(
//                                    venta = venta,
//                                    onCambiarEstado = { nuevoEstado, razon ->
//                                        viewModel.actualizarEstadoVenta(
//                                            idVenta = venta.idVenta,
//                                            nuevoEstado = nuevoEstado,
//                                            idDueno = idDueno,
//                                            razonCancelado = razon
//                                        )
//                                    },
//                                    onVerDetalles = {
//                                        // Navegamos a la pantalla de detalles de venta
//                                        navController.navigate(
//                                            Pantallas.GrafoVentas.DetalleVenta.crearRuta(venta.idVenta)
//                                        )
//                                    }
//                                )
//                            }
//                        }
//                    }
//                }
//
//                is EstadoLista.Error -> {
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
//                            text = "Error al cargar ventas",
//                            style = MaterialTheme.typography.titleMedium,
//                            color = MaterialTheme.colorScheme.error
//                        )
//                        Spacer(modifier = Modifier.height(8.dp))
//                        Text(text = estado.mensaje)
//                        Spacer(modifier = Modifier.height(16.dp))
//                        Button(onClick = { viewModel.recargarVentas() }) {
//                            Text("Reintentar")
//                        }
//                    }
//                }
//            }
//        }
//    }
//
//    // ==================== DIÁLOGO DE CAMBIO DE ESTADO ====================
////    if (mostrarDialogoCambioEstado && ventaSeleccionada != null) {
////        DialogoCambioEstado(
////            venta = ventaSeleccionada!!,
////            onDismiss = {
////                mostrarDialogoCambioEstado = false
////                ventaSeleccionada = null
////            },
////            onConfirmar = { nuevoEstado, razon ->
////                viewModel.actualizarEstadoVenta(
////                    idVenta = ventaSeleccionada!!.idVenta,
////                    nuevoEstado = nuevoEstado,
////                    idDueno = idDueno,
////                    razonCancelado = razon
////                )
////                mostrarDialogoCambioEstado = false
////                ventaSeleccionada = null
////            }
////        )
////    }
//}
//
///**
// * Card con resumen del día.
// */
//@Composable
//fun ResumenDiaCard(ventas: List<Venta>) {
//    val totalVentas = ventas.size
//    val totalIngresos = ventas.filter { !it.estaCancelada() }.sumOf { it.total.toDouble() }
//    val pendientes = ventas.count { it.estaPendiente() }
//    val enPreparacion = ventas.count { it.estaEnPreparacion() }
//    val listos = ventas.count { it.estaLista() }
//    val cancelados = ventas.count { it.estaCancelada() }
//
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        colors = CardDefaults.cardColors(
//            containerColor = MaterialTheme.colorScheme.primaryContainer
//        )
//    ) {
//        Column(
//            modifier = Modifier.padding(16.dp),
//            verticalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//            Text(
//                text = "Resumen del Día",
//                style = MaterialTheme.typography.titleMedium,
//                fontWeight = FontWeight.Bold
//            )
//
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween
//            ) {
//                Column {
//                    Text("Total Ventas:", style = MaterialTheme.typography.bodySmall)
//                    Text(
//                        text = "$totalVentas",
//                        style = MaterialTheme.typography.titleLarge,
//                        fontWeight = FontWeight.Bold
//                    )
//                }
//                Column(horizontalAlignment = Alignment.End) {
//                    Text("Ingresos:", style = MaterialTheme.typography.bodySmall)
//                    Text(
//                        text = "Bs. ${String.format("%.2f", totalIngresos)}",
//                        style = MaterialTheme.typography.titleLarge,
//                        fontWeight = FontWeight.Bold,
//                        color = MaterialTheme.colorScheme.primary
//                    )
//                }
//            }
//
//            Divider()
//
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceEvenly
//            ) {
//                EstadoChip("Pendiente", pendientes, MaterialTheme.colorScheme.tertiary)
//                EstadoChip("Preparando", enPreparacion, MaterialTheme.colorScheme.primary)
//                EstadoChip("Listo", listos, Color(0xFF4CAF50))
//                EstadoChip("Cancelado", cancelados, MaterialTheme.colorScheme.error)
//            }
//        }
//    }
//}
//
//@Composable
//fun EstadoChip(label: String, count: Int, color: Color) {
//    Column(horizontalAlignment = Alignment.CenterHorizontally) {
//        Text(
//            text = "$count",
//            style = MaterialTheme.typography.titleMedium,
//            fontWeight = FontWeight.Bold,
//            color = color
//        )
//        Text(
//            text = label,
//            style = MaterialTheme.typography.bodySmall
//        )
//    }
//}
//
///**
// * Card de venta individual.
// */
//@Composable
//fun VentaCard(
//    venta: Venta,
//    onCambiarEstado: (Int, String?) -> Unit,
//    onVerDetalles: () -> Unit
//) {
//    val estadoColor = when (venta.estado) {
//        EstadoVenta.PENDIENTE -> MaterialTheme.colorScheme.tertiary
//        EstadoVenta.EN_PREPARACION -> MaterialTheme.colorScheme.primary
//        EstadoVenta.LISTO -> Color(0xFF4CAF50)
//        EstadoVenta.CANCELADO -> MaterialTheme.colorScheme.error
//        else -> MaterialTheme.colorScheme.outline
//    }
//
//    var isCancelling by remember { mutableStateOf(false) }
//    var razonCancelacion by remember { mutableStateOf("") }
//
//    val canProgress = venta.estaPendiente() || venta.estaEnPreparacion()
//    val canCancel = !venta.estaLista() && !venta.estaCancelada()
//
//    val dismissState = rememberSwipeToDismissBoxState(
//        confirmValueChange = { dismissValue ->
//            when (dismissValue) {
//                // Caso 1: Deslizar de Izquierda a Derecha (Swipe Right 👉)
//                SwipeToDismissBoxValue.StartToEnd -> {
//                    if (canProgress) {
//                        val nuevoEstado = if (venta.estaPendiente()) {
//                            EstadoVenta.EN_PREPARACION
//                        } else {
//                            EstadoVenta.LISTO
//                        }
//                        onCambiarEstado(nuevoEstado, null)
//                    }
//                    false // Retornamos false para que el UI no desaparezca, se actualizará desde el estado
//                }
//                // Caso 2: Deslizar de Derecha a Izquierda (Swipe Left 👈)
//                SwipeToDismissBoxValue.EndToStart -> {
//                    if (canCancel) {
//                        isCancelling = true
//                    }
//                    false // Retornamos false para mostrar nuestra propia UI de cancelación inline
//                }
//                else -> false
//            }
//        }
//    )
//
//    SwipeToDismissBox(
//        state = dismissState,
//        // 1. Reglas de activación del swipe (Los semáforos en acción)
//        enableDismissFromStartToEnd = canProgress && !isCancelling,
//        enableDismissFromEndToStart = canCancel && !isCancelling,
//        // 2. Lo que se dibuja detrás de la tarjeta
//        backgroundContent = {
//            val direction = dismissState.dismissDirection
//            // 3. Animación de Colores
//            val color by animateColorAsState(
//                //dismissState.targetValue
//                targetValue = when (direction) {
//                    SwipeToDismissBoxValue.StartToEnd -> Color(0xFF4CAF50) // Verde para avanzar
//                    SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.error // Rojo para cancelar
//                    else -> Color.Transparent
//                },
//                label = "swipe_color"
//            )
//            // 4. Alineación del Ícono
//            val alignment = when (direction) {
//                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
//                SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
//                else -> Alignment.Center
//            }
//
//            // 5. ¡NUEVO! Evaluamos qué texto mostrar en lugar del ícono
//            val textoAccion = when (direction) {
//                // Si desliza a la derecha (Avanzar)
//                SwipeToDismissBoxValue.StartToEnd -> {
//                    if (venta.estaPendiente()) "A Preparación"
//                    else if (venta.estaEnPreparacion()) "✅   Listo"
//                    else ""
//                }
//                // Si desliza a la izquierda (Cancelar)
//                SwipeToDismissBoxValue.EndToStart -> "Cancelar   ❌"
//
//                else -> "" // Si no está deslizando, no hay texto
//            }
////            // 5. Selección del Ícono
////            val icon = when (direction) {
////                SwipeToDismissBoxValue.StartToEnd -> Icons.Default.Check
////                SwipeToDismissBoxValue.EndToStart -> Icons.Default.Close
////                else -> null
////            }
//
//            // 6. El Contenedor Visual
//            Box(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .background(color, shape = CardDefaults.shape)
//                    .padding(horizontal = 24.dp),
//                contentAlignment = alignment
//            ) {
//                // ¡NUEVO! Reemplazamos el Icon por un Text
//                if (textoAccion.isNotEmpty()) {
//                    Text(
//                        text = textoAccion,
//                        color = Color.White,
//                        fontWeight = FontWeight.Bold, // Para que resalte bien
//                        style = MaterialTheme.typography.titleMedium
//                    )
//                }
////                icon?.let {
////                    Icon(
////                        imageVector = it,
////                        contentDescription = null,
////                        tint = Color.White,
////                        modifier = Modifier.size(32.dp)
////                    )
////                }
//            }
//        },
//        // ... (Aquí iría el content, la tarjeta principal)
//        content = {
//            Card(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .clickable { if (!isCancelling) onVerDetalles() },
//                colors = CardDefaults.cardColors(
//                    containerColor = MaterialTheme.colorScheme.surface
//                ),
//                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
//            ) {
//                Column(modifier = Modifier.fillMaxWidth()) {
//                    // --- PARTE A: LA INFORMACIÓN DE LA VENTA ---
//                    Row(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(16.dp),
//                        horizontalArrangement = Arrangement.spacedBy(12.dp)
//                    ) {
//
//                        // 1. La barrita de color a la izquierda
//                        // Indicador de estado
//                        Box(
//                            modifier = Modifier
//                                .width(4.dp)
//                                .height(60.dp)
//                                .background(estadoColor)
//                        )
//
//                        // 2. El bloque con tod0 el texto (ID, Hora, Chips, Total)
//                        Column(modifier = Modifier.weight(1f)) {
//                            Row(
//                                modifier = Modifier.fillMaxWidth(),
//                                horizontalArrangement = Arrangement.SpaceBetween
//                            ) {
//                                Text(
//                                    text = "Venta #${venta.idVenta}",
//                                    style = MaterialTheme.typography.titleMedium,
//                                    fontWeight = FontWeight.Bold
//                                )
//                                Text(
//                                    text = venta.horaVenta,
//                                    style = MaterialTheme.typography.bodyMedium
//                                )
//                            }
//
//                            Spacer(modifier = Modifier.height(4.dp))
//
//                            Row(
//                                horizontalArrangement = Arrangement.spacedBy(8.dp)
//                            ) {
//                                AssistChip(
//                                    onClick = {},
//                                    label = { Text(venta.obtenerNombreEstado()) },
//                                    colors = AssistChipDefaults.assistChipColors(
//                                        containerColor = estadoColor.copy(alpha = 0.2f),
//                                        labelColor = estadoColor
//                                    )
//                                )
//                                AssistChip(
//                                    onClick = {},
//                                    label = { Text(venta.obtenerNombreFormaPago()) }
//                                )
//                            }
//
//                            Spacer(modifier = Modifier.height(4.dp))
//
//                            Text(
//                                text = "Total: Bs. ${venta.totalFormateado()}",
//                                style = MaterialTheme.typography.titleMedium,
//                                color = MaterialTheme.colorScheme.primary,
//                                fontWeight = FontWeight.Bold
//                            )
//                        }
//                    }
//
//                    // --- PARTE B: LA INTERFAZ DE CANCELACIÓN (Solo si isCancelling es true) ---
//                    // Interfaz Condicional para Cancelación
//                    if (isCancelling) {
//                        Divider()
//                        Column(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f))
//                                .padding(16.dp),
//                            verticalArrangement = Arrangement.spacedBy(12.dp)
//                        ) {
//                            Text(
//                                text = "Motivo de cancelación",
//                                style = MaterialTheme.typography.titleSmall,
//                                color = MaterialTheme.colorScheme.error,
//                                fontWeight = FontWeight.Bold
//                            )
//
//                            OutlinedTextField(
//                                value = razonCancelacion,
//                                onValueChange = { razonCancelacion = it },
//                                label = { Text("Escribe la razón aquí...") },
//                                modifier = Modifier.fillMaxWidth(),
//                                singleLine = true
//                            )
//
//                            Row(
//                                modifier = Modifier.fillMaxWidth(),
//                                horizontalArrangement = Arrangement.Center,
//                                verticalAlignment = Alignment.CenterVertically
//                            ) {
//                                TextButton(
//                                    onClick = {
//                                        isCancelling = false
//                                        razonCancelacion = ""
//                                    }
//                                ) {
//                                    Text("Atrás")
//                                }
//                                Spacer(modifier = Modifier.width(15.dp))
//                                Button(
//                                    onClick = {
//                                        onCambiarEstado(EstadoVenta.CANCELADO, razonCancelacion)
//                                        isCancelling = false
//                                        razonCancelacion = ""
//                                    },
//                                    enabled = razonCancelacion.isNotBlank(),
//                                    colors = ButtonDefaults.buttonColors(
//                                        containerColor = MaterialTheme.colorScheme.error
//                                    )
//                                ) {
//                                    Text("Confirmar")
//                                }
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    )
//}