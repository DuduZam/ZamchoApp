package com.dutech.kioskoauthmanager.presentation.Reporte

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.dutech.kioskoauthmanager.di.RepositoryProvider
import com.dutech.kioskoauthmanager.domain.model.ReporteProducto
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Pantalla de reporte de productos.
 *
 * Muestra estadísticas de productos vendidos en diferentes períodos:
 * - Hoy
 * - Ayer
 * - Semana
 * - Mes
 * - Año
 * - Personalizable (rango de fechas)
 *
 * @param navController Controlador de navegación
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReporteProductosScreen(
    navController: NavController
) {
    // ==================== SETUP DE VIEWMODEL ====================

    val context = LocalContext.current
    val repositoryProvider = remember { RepositoryProvider.getInstance(context) }

    val viewModel: ReporteProductoViewModel = viewModel(
        factory = repositoryProvider.reporteProductoViewModelFactory()
    )

    // ==================== ESTADOS ====================

    val estadoReporte by viewModel.estadoReporte.collectAsState()
    val periodoSeleccionado by viewModel.periodoSeleccionado.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var mostrarDialogoPersonalizable by remember { mutableStateOf(false) }

    // ==================== EFECTOS ====================

    // Cargar reporte de HOY al iniciar
    LaunchedEffect(Unit) {
        viewModel.cargarReporteHoy()
    }

    // ==================== UI ====================

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reporte de Productos") },
                actions = {
                    IconButton(onClick = { viewModel.recargarReporte() }) {
                        Icon(Icons.Default.Refresh, "Recargar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Selector de período
            SelectorPeriodo(
                periodoSeleccionado = periodoSeleccionado,
                onPeriodoSeleccionado = { periodo ->
                    when (periodo) {
                        PeriodoReporte.HOY -> viewModel.cargarReporteHoy()
                        PeriodoReporte.AYER -> viewModel.cargarReporteAyer()
                        PeriodoReporte.SEMANA -> viewModel.cargarReporteSemana()
                        PeriodoReporte.MES -> viewModel.cargarReporteMes()
                        PeriodoReporte.ANIO -> viewModel.cargarReporteAnio()
                        PeriodoReporte.PERSONALIZABLE -> {
                            mostrarDialogoPersonalizable = true
                        }
                    }
                }
            )

            Divider()

            // Contenido según el estado
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (val estado = estadoReporte) {
                    is EstadoReporteProducto.Inicial -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    is EstadoReporteProducto.Cargando -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    is EstadoReporteProducto.Exitoso -> {
                        val reportes = estado.reportes

                        if (reportes.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.Info,
                                    null,
                                    modifier = Modifier.size(64.dp),
                                    tint = MaterialTheme.colorScheme.outline
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "No hay ventas en este período",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        } else {
                            ListaReporteProductos(reportes = reportes)
                        }
                    }

                    is EstadoReporteProducto.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Error al cargar reporte",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = estado.mensaje)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.recargarReporte() }) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
            }
        }
    }

    // ==================== DIÁLOGO PERSONALIZABLE ====================

    if (mostrarDialogoPersonalizable) {
        DialogoFechaPersonalizable(
            onDismiss = { mostrarDialogoPersonalizable = false },
            onConfirmar = { fechaInicio, fechaFin ->
                viewModel.cargarReportePersonalizable(fechaInicio, fechaFin)
                mostrarDialogoPersonalizable = false
            }
        )
    }
}

/**
 * Selector de período horizontal con chips.
 */
@Composable
fun SelectorPeriodo(
    periodoSeleccionado: PeriodoReporte,
    onPeriodoSeleccionado: (PeriodoReporte) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChipPeriodo(
                    texto = "Hoy",
                    seleccionado = periodoSeleccionado == PeriodoReporte.HOY,
                    onClick = { onPeriodoSeleccionado(PeriodoReporte.HOY) }
                )
                ChipPeriodo(
                    texto = "Ayer",
                    seleccionado = periodoSeleccionado == PeriodoReporte.AYER,
                    onClick = { onPeriodoSeleccionado(PeriodoReporte.AYER) }
                )
                ChipPeriodo(
                    texto = "Semana",
                    seleccionado = periodoSeleccionado == PeriodoReporte.SEMANA,
                    onClick = { onPeriodoSeleccionado(PeriodoReporte.SEMANA) }
                )
            }
        }
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChipPeriodo(
                    texto = "Mes",
                    seleccionado = periodoSeleccionado == PeriodoReporte.MES,
                    onClick = { onPeriodoSeleccionado(PeriodoReporte.MES) }
                )
                ChipPeriodo(
                    texto = "Año",
                    seleccionado = periodoSeleccionado == PeriodoReporte.ANIO,
                    onClick = { onPeriodoSeleccionado(PeriodoReporte.ANIO) }
                )
                ChipPeriodo(
                    texto = "Personalizable",
                    seleccionado = periodoSeleccionado == PeriodoReporte.PERSONALIZABLE,
                    onClick = { onPeriodoSeleccionado(PeriodoReporte.PERSONALIZABLE) }
                )
            }
        }
    }
}

/**
 * Chip individual de período.
 */
@Composable
fun ChipPeriodo(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = seleccionado,
        onClick = onClick,
        label = { Text(texto) },
        leadingIcon = if (seleccionado) {
            { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)) }
        } else null
    )
}

/**
 * Lista de reportes de productos.
 */
@Composable
fun ListaReporteProductos(reportes: List<ReporteProducto>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Resumen general
        item {
            ResumenGeneralProductos(reportes = reportes)
        }

        // Lista de productos
        items(reportes) { reporte ->
            ReporteProductoCard(reporte = reporte)
        }
    }
}

/**
 * Card con resumen general de productos.
 */
@Composable
fun ResumenGeneralProductos(reportes: List<ReporteProducto>) {
    val totalProductos = reportes.size
    val totalVendido = reportes.sumOf { it.cantidadVendida }
    val totalIngresos = reportes.sumOf { it.ingresosTotales.toDouble() }.toFloat()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Resumen General",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MetricaChip(
                    label = "Productos",
                    valor = "$totalProductos",
                    icono = Icons.Default.ShoppingCart
                )
                MetricaChip(
                    label = "Unidades",
                    valor = "$totalVendido",
                    icono = Icons.Default.Inventory
                )
                MetricaChip(
                    label = "Ingresos",
                    valor = "${String.format("%.0f", totalIngresos)} Bs",
                    icono = Icons.Default.AttachMoney
                )
            }
        }
    }
}

/**
 * Chip de métrica individual.
 */
@Composable
fun MetricaChip(label: String, valor: String, icono: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            icono,
            null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = valor,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

/**
 * Card de reporte de producto individual.
 */
@Composable
fun ReporteProductoCard(reporte: ReporteProducto) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = reporte.nombreProducto,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = reporte.porcentajeFormateado(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            Divider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Cantidad Vendida",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${reporte.cantidadVendida} unidades",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Ingresos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Bs ${reporte.ingresosFormateados()}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Ticket Promedio: Bs ${reporte.ticketPromedioFormateado()}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

/**
 * Diálogo para seleccionar rango de fechas personalizable.
 */
@Composable
fun DialogoFechaPersonalizable(
    onDismiss: () -> Unit,
    onConfirmar: (fechaInicio: String, fechaFin: String) -> Unit
) {
    var fechaInicio by remember { mutableStateOf("") }
    var fechaFin by remember { mutableStateOf("") }

    // Inicializar con fecha de hoy
    LaunchedEffect(Unit) {
        val hoy = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
        fechaInicio = hoy
        fechaFin = hoy
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Seleccionar Período Personalizado") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = fechaInicio,
                    onValueChange = { fechaInicio = it },
                    label = { Text("Fecha Inicio (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = fechaFin,
                    onValueChange = { fechaFin = it },
                    label = { Text("Fecha Fin (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text(
                    text = "Ejemplo: 2026-01-01",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmar(fechaInicio, fechaFin) },
                enabled = fechaInicio.isNotBlank() && fechaFin.isNotBlank()
            ) {
                Text("Consultar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}