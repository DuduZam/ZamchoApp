package com.dutech.kioskoauthmanager.presentation.Reporte

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.dutech.kioskoauthmanager.domain.model.ReporteVentas
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Pantalla de reporte de ventas.
 *
 * Muestra estadísticas generales de ventas en diferentes períodos:
 * - Cantidad de pedidos (exitosos y cancelados)
 * - Total de ingresos
 * - Forma de pago (Efectivo/QR)
 * - Hora pico
 * - Ticket promedio
 * - Horarios de jornada
 *
 * @param navController Controlador de navegación
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReporteVentasScreen(
    navController: NavController
) {
    // ==================== SETUP DE VIEWMODEL ====================

    val context = LocalContext.current
    val repositoryProvider = remember { RepositoryProvider.getInstance(context) }

    val viewModel: ReporteVentasViewModel = viewModel(
        factory = repositoryProvider.reporteVentasViewModelFactory()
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
                title = { Text("Reporte de Ventas") },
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
                    is EstadoReporteVentas.Inicial -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    is EstadoReporteVentas.Cargando -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    is EstadoReporteVentas.Exitoso -> {
                        val reporte = estado.reporte

                        if (!reporte.tieneVentas()) {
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
                            ContenidoReporteVentas(reporte = reporte)
                        }
                    }

                    is EstadoReporteVentas.Error -> {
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
 * Contenido del reporte de ventas.
 */
@Composable
fun ContenidoReporteVentas(reporte: ReporteVentas) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Card principal con métricas destacadas
        item {
            CardMetricasPrincipales(reporte = reporte)
        }

        // Card de pedidos
        item {
            CardPedidos(reporte = reporte)
        }

        // Card de forma de pago
        item {
            CardFormaPago(reporte = reporte)
        }

        // Card de horarios y rendimiento
        item {
            CardHorarios(reporte = reporte)
        }
    }
}

/**
 * Card con métricas principales destacadas.
 */
@Composable
fun CardMetricasPrincipales(reporte: ReporteVentas) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Resumen General",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Total de ingresos (destacado)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "TOTAL INGRESOS",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Bs ${reporte.totalIngresosFormateado()}",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            // Métricas secundarias
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MetricaSecundaria(
                    label = "Pedidos Totales",
                    valor = "${reporte.cantidadPedidos}",
                    icono = Icons.Default.ShoppingCart
                )
                MetricaSecundaria(
                    label = "Ticket Promedio",
                    valor = "Bs ${reporte.ticketPromedioFormateado()}",
                    icono = Icons.Default.AttachMoney
                )
            }
        }
    }
}

/**
 * Métrica secundaria para el card principal.
 */
@Composable
fun MetricaSecundaria(label: String, valor: String, icono: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            icono,
            null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Card de información de pedidos (exitosos/cancelados).
 */
@Composable
fun CardPedidos(reporte: ReporteVentas) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Assessment,
                    null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Análisis de Pedidos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Divider()

            // Pedidos exitosos
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Exitosos",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${reporte.cantidadPedidosExitosos}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF4CAF50).copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = reporte.porcentajeExitososFormateado(),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4CAF50)
                        )
                    }
                }
            }

            // Pedidos cancelados
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.Cancel,
                        null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Cancelados",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${reporte.cantidadPedidosCancelados}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = reporte.porcentajeCanceladosFormateado(),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

/**
 * Card de información de forma de pago.
 */
@Composable
fun CardFormaPago(reporte: ReporteVentas) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Payment,
                    null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Forma de Pago",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Divider()

            // Efectivo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Money,
                            null,
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Efectivo",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${reporte.pedidosEfectivo} pedidos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "Bs ${reporte.ingresosEfectivoFormateado()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50)
                )
            }

            // QR
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.QrCode,
                            null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "QR",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${reporte.pedidosQr} pedidos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "Bs ${reporte.ingresosQrFormateado()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

/**
 * Card de horarios y rendimiento.
 */
@Composable
fun CardHorarios(reporte: ReporteVentas) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Schedule,
                    null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Horarios y Rendimiento",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Divider()

            // Hora pico
            if (reporte.horaPico != null) {
                FilaInformacion(
                    icono = Icons.Default.TrendingUp,
                    label = "Hora Pico",
                    valor = reporte.horaPico,
                    iconColor = MaterialTheme.colorScheme.primary
                )
            }

            // Horarios de jornada
            if (reporte.horaInicioJornada != null && reporte.horaFinJornada != null) {
                FilaInformacion(
                    icono = Icons.Default.AccessTime,
                    label = "Jornada",
                    valor = "${reporte.horaInicioJornada} - ${reporte.horaFinJornada}",
                    iconColor = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

/**
 * Fila de información genérica.
 */
@Composable
fun FilaInformacion(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    valor: String,
    iconColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                icono,
                null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Text(
            text = valor,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}