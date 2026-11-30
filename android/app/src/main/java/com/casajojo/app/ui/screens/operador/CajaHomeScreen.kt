package com.casajojo.app.ui.screens.caja

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.casajojo.app.model.EstadoPedido
import com.casajojo.app.model.Pedido
import com.casajojo.app.ui.theme.DarkBackground
import com.casajojo.app.ui.theme.DarkSurface
import com.casajojo.app.ui.theme.DarkSurfaceVariant
import com.casajojo.app.ui.theme.ErrorRed
import com.casajojo.app.ui.theme.OrangePrimary
import com.casajojo.app.ui.theme.OrangeSecondary
import com.casajojo.app.ui.theme.TextMuted
import com.casajojo.app.ui.theme.TextWhite
import com.casajojo.app.ui.theme.YellowLogo
import com.casajojo.app.viewmodel.CajaViewModel

private val GreenListo = Color(0xFF2E7D32)
private val GreenListoTexto = Color(0xFF81C784)

private data class BotonEstadoConfig(
    val texto: String,
    val icono: ImageVector,
    val fondo: Color,
    val contenido: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CajaScreen(
    cajaViewModel: CajaViewModel = viewModel(),
    onVolverClick: () -> Unit = {}
) {

    val listaPedidos by cajaViewModel.pedidos.collectAsState()
    val filtroActivo by cajaViewModel.filtroEstado.collectAsState()
    val conteos by cajaViewModel.conteosPorEstado.collectAsState()

    val cargando by cajaViewModel.cargando.collectAsState()
    val error by cajaViewModel.error.collectAsState()

    val totalGeneral = conteos[null] ?: 0

    // Los pedidos entregados y cancelados ya no están activos.
    val activosCount = totalGeneral -
            (conteos[EstadoPedido.ENTREGADO] ?: 0) -
            (conteos[EstadoPedido.CANCELADO] ?: 0)

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Comandas de Caja",
                            color = YellowLogo,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )

                        Text(
                            text = if (activosCount == 1) {
                                "1 comanda activa"
                            } else {
                                "$activosCount comandas activas"
                            },
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                },

                navigationIcon = {
                    IconButton(onClick = onVolverClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = YellowLogo
                        )
                    }
                },

                actions = {

                    // Recupera nuevamente los pedidos desde AWS.
                    IconButton(
                        onClick = {
                            cajaViewModel.cargarPedidos()
                        },
                        enabled = !cargando
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar comandas",
                            tint = YellowLogo
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSurface
                )
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {

            // Indicador de operaciones pendientes.
            if (cargando) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = YellowLogo,
                    trackColor = DarkSurface
                )

                Text(
                    text = "Actualizando comandas...",
                    color = TextMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }

            // Mensajes de error del backend.
            error?.let { mensaje ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = ErrorRed.copy(alpha = 0.15f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = mensaje,
                            color = ErrorRed,
                            fontSize = 13.sp
                        )

                        Row {
                            TextButton(
                                onClick = {
                                    cajaViewModel.cargarPedidos()
                                },
                                enabled = !cargando
                            ) {
                                Text(
                                    text = "Actualizar datos",
                                    color = YellowLogo
                                )
                            }

                            TextButton(
                                onClick = {
                                    cajaViewModel.limpiarError()
                                }
                            ) {
                                Text(
                                    text = "Cerrar",
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "Pedidos de todas las jornadas",
                color = TextMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 6.dp
                )
            )

            BarraFiltrosCaja(
                filtroActivo = filtroActivo,
                obtenerConteo = { estado ->
                    conteos[estado] ?: 0
                },
                onSeleccionarFiltro = {
                    cajaViewModel.seleccionarFiltro(it)
                }
            )

            if (listaPedidos.isEmpty()) {

                if (!cargando && error == null) {

                    EstadoVacioCaja(
                        hayPedidosEnGeneral = totalGeneral > 0,
                        filtroActivo = filtroActivo,
                        onVerTodos = {
                            cajaViewModel.seleccionarFiltro(null)
                        }
                    )
                }

            } else {

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(
                        top = 6.dp,
                        bottom = 20.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    items(
                        items = listaPedidos,
                        key = { it.id }
                    ) { pedido ->

                        TarjetaPedidoCaja(
                            pedido = pedido,
                            cargando = cargando,
                            onAvanzarEstado = {
                                cajaViewModel.avanzarEstado(pedido)
                            }
                        )
                    }
                }
            }
        }
    }
}

// FILTROS DE PEDIDOS
@Composable
private fun BarraFiltrosCaja(
    filtroActivo: EstadoPedido?,
    obtenerConteo: (EstadoPedido?) -> Int,
    onSeleccionarFiltro: (EstadoPedido?) -> Unit
) {

    val opciones = listOf(
        null to "Todos",
        EstadoPedido.RECIBIDO to EstadoPedido.RECIBIDO.etiquetaCorta,
        EstadoPedido.EN_PREPARACION to EstadoPedido.EN_PREPARACION.etiquetaCorta,
        EstadoPedido.LISTO to EstadoPedido.LISTO.etiquetaCorta,
        EstadoPedido.ENTREGADO to EstadoPedido.ENTREGADO.etiquetaCorta,
        EstadoPedido.CANCELADO to EstadoPedido.CANCELADO.etiquetaCorta
    )

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        items(opciones) { opcion ->

            val estado = opcion.first
            val titulo = opcion.second
            val cantidad = obtenerConteo(estado)
            val seleccionado = filtroActivo == estado

            FilterChip(
                selected = seleccionado,
                onClick = {
                    onSeleccionarFiltro(estado)
                },
                label = {
                    Text(
                        text = "$titulo ($cantidad)",
                        fontSize = 12.sp,
                        fontWeight = if (seleccionado) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Medium
                        }
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = YellowLogo,
                    selectedLabelColor = DarkBackground,
                    containerColor = DarkSurface,
                    labelColor = TextMuted
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = seleccionado,
                    borderColor = TextMuted.copy(alpha = 0.25f),
                    selectedBorderColor = YellowLogo
                )
            )
        }
    }
}

// MENSAJE CUANDO NO EXISTEN PEDIDOS
@Composable
private fun EstadoVacioCaja(
    hayPedidosEnGeneral: Boolean,
    filtroActivo: EstadoPedido?,
    onVerTodos: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                contentDescription = null,
                tint = TextMuted.copy(alpha = 0.5f),
                modifier = Modifier.size(56.dp)
            )

            Text(
                text = if (!hayPedidosEnGeneral) {
                    "No hay comandas ingresadas por el momento."
                } else {
                    "No hay comandas en estado \"${filtroActivo?.etiqueta ?: ""}\"."
                },
                color = TextMuted,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            if (hayPedidosEnGeneral && filtroActivo != null) {

                TextButton(onClick = onVerTodos) {
                    Text(
                        text = "Ver todas las comandas",
                        color = YellowLogo,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// TARJETA INDIVIDUAL DE LA COMANDA
@Composable
fun TarjetaPedidoCaja(
    pedido: Pedido,
    cargando: Boolean,
    onAvanzarEstado: () -> Unit
) {

    val context = LocalContext.current

    val esFinalizado =
        pedido.estado == EstadoPedido.ENTREGADO ||
                pedido.estado == EstadoPedido.CANCELADO

    val numeroComanda = "#${pedido.id.toString().padStart(2, '0')}"

    // Colores asociados a los cinco estados del backend.
    val colorAcentoEstado = when (pedido.estado) {

        EstadoPedido.RECIBIDO -> OrangePrimary
        EstadoPedido.EN_PREPARACION -> YellowLogo
        EstadoPedido.LISTO -> GreenListo
        EstadoPedido.ENTREGADO -> TextMuted
        EstadoPedido.CANCELADO -> ErrorRed
    }

    val colorFondoBadge = when (pedido.estado) {

        EstadoPedido.RECIBIDO ->
            OrangePrimary.copy(alpha = 0.2f)

        EstadoPedido.EN_PREPARACION ->
            YellowLogo.copy(alpha = 0.2f)

        EstadoPedido.LISTO ->
            GreenListo.copy(alpha = 0.28f)

        EstadoPedido.ENTREGADO ->
            DarkBackground

        EstadoPedido.CANCELADO ->
            ErrorRed.copy(alpha = 0.2f)
    }

    val colorTextoBadge = when (pedido.estado) {

        EstadoPedido.RECIBIDO -> OrangePrimary
        EstadoPedido.EN_PREPARACION -> YellowLogo
        EstadoPedido.LISTO -> GreenListoTexto
        EstadoPedido.ENTREGADO -> TextMuted
        EstadoPedido.CANCELADO -> ErrorRed
    }

    // Configuración del botón según el estado actual.
    val configBoton = when (pedido.estado) {

        EstadoPedido.RECIBIDO -> BotonEstadoConfig(
            texto = "Iniciar Preparación",
            icono = Icons.Default.Restaurant,
            fondo = OrangePrimary,
            contenido = TextWhite
        )

        EstadoPedido.EN_PREPARACION -> BotonEstadoConfig(
            texto = "Marcar Listo",
            icono = Icons.Default.CheckCircle,
            fondo = YellowLogo,
            contenido = DarkBackground
        )

        EstadoPedido.LISTO -> BotonEstadoConfig(
            texto = "Marcar Entregado",
            icono = Icons.Default.DoneAll,
            fondo = GreenListo,
            contenido = TextWhite
        )

        EstadoPedido.ENTREGADO -> BotonEstadoConfig(
            texto = "Entregado",
            icono = Icons.Default.CheckCircle,
            fondo = DarkBackground,
            contenido = TextMuted
        )

        EstadoPedido.CANCELADO -> BotonEstadoConfig(
            texto = "Cancelado",
            icono = Icons.Default.Close,
            fondo = DarkBackground,
            contenido = ErrorRed
        )
    }

    // Agrupa las porciones repetidas del mismo plato.
    val platosAgrupados = pedido.platosSeleccionados.groupBy {
        it.idMenuDetalle ?: it.id
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(
                if (pedido.estado == EstadoPedido.ENTREGADO) {
                    0.68f
                } else {
                    1f
                }
            ),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurface
        ),
        shape = RoundedCornerShape(16.dp),
        border = if (pedido.estado == EstadoPedido.ENTREGADO) {
            null
        } else {
            BorderStroke(
                1.dp,
                colorAcentoEstado.copy(alpha = 0.7f)
            )
        }
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            // ENCABEZADO DEL PEDIDO
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Surface(
                        color = DarkSurfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = numeroComanda,
                            color = TextWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(
                                horizontal = 8.dp,
                                vertical = 3.dp
                            )
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "Hora retiro",
                            tint = YellowLogo,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        Text(
                            text = "${pedido.horaRetiro.take(5)} hrs",
                            color = YellowLogo,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    color = colorFondoBadge,
                    shape = RoundedCornerShape(8.dp)
                ) {

                    Text(
                        text = pedido.estado.etiqueta.uppercase(),
                        color = colorTextoBadge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(
                            horizontal = 9.dp,
                            vertical = 4.dp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // FECHA DE RETIRO
            Text(
                text = "Fecha de retiro: ${pedido.fechaMenu}",
                color = TextMuted,
                fontSize = 12.sp
            )

            // IDENTIFICACIÓN DE PEDIDOS MASIVOS
            if (pedido.pedidoMasivo) {

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    color = OrangePrimary.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "PEDIDO MASIVO",
                        color = OrangePrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(
                            horizontal = 8.dp,
                            vertical = 4.dp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            BarraProgresoPedido(
                estadoActual = pedido.estado
            )

            Spacer(modifier = Modifier.height(12.dp))

            // NOMBRE DEL CLIENTE
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = pedido.nombreCliente,
                    color = TextWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // TELÉFONO DEL CLIENTE
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(
                        enabled = pedido.telefonoCliente.isNotBlank()
                    ) {
                        try {

                            val intent = Intent(
                                Intent.ACTION_DIAL,
                                Uri.fromParts(
                                    "tel",
                                    pedido.telefonoCliente,
                                    null
                                )
                            )

                            context.startActivity(intent)

                        } catch (e: ActivityNotFoundException) {

                            Toast.makeText(
                                context,
                                "No hay una aplicación de llamadas disponible",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .padding(vertical = 2.dp)
            ) {

                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = "Llamar cliente",
                    tint = YellowLogo,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = "${pedido.telefonoCliente} (Llamar)",
                    color = YellowLogo,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = TextMuted.copy(alpha = 0.2f)
            )

            // DETALLE DE LOS PRODUCTOS
            Text(
                text = "Detalle del Pedido (${pedido.platosSeleccionados.size})",
                color = TextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            platosAgrupados.values.forEach { grupo ->

                val plato = grupo.first()
                val cantidad = grupo.size
                val subtotal = grupo.sumOf {
                    it.precio.toLong()
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "$cantidad x ${plato.nombre}",
                            color = TextWhite,
                            fontSize = 14.sp
                        )

                        Text(
                            text = plato.categoria,
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Text(
                        text = "$$subtotal",
                        color = YellowLogo,
                        fontSize = 14.sp
                    )
                }
            }

            // OBSERVACIONES ALIMENTARIAS
            if (pedido.observaciones.isNotBlank()) {

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = OrangePrimary.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        OrangePrimary.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Row(
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 8.dp
                        ),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Observación alimentaria",
                            tint = OrangePrimary,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(16.dp)
                        )

                        Text(
                            text = "Obs: ${pedido.observaciones}",
                            color = OrangeSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = TextMuted.copy(alpha = 0.2f)
            )

            // PRECIO TOTAL Y AVANCE DE ESTADO
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column {

                    Text(
                        text = "Total",
                        color = TextMuted,
                        fontSize = 11.sp
                    )

                    // Precio confirmado por el backend.
                    Text(
                        text = "$${pedido.precioTotal}",
                        color = YellowLogo,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Button(
                    onClick = onAvanzarEstado,
                    enabled = !esFinalizado && !cargando,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = configBoton.fondo,
                        contentColor = configBoton.contenido,
                        disabledContainerColor = DarkBackground,
                        disabledContentColor =
                            if (pedido.estado == EstadoPedido.CANCELADO) {
                                ErrorRed
                            } else {
                                TextMuted
                            }
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {

                    Icon(
                        imageVector = configBoton.icono,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = configBoton.texto,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

// BARRA DE PROGRESO DEL PEDIDO
@Composable
private fun BarraProgresoPedido(
    estadoActual: EstadoPedido
) {

    // Un pedido cancelado no continúa su preparación.
    if (estadoActual == EstadoPedido.CANCELADO) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(ErrorRed)
        )

        return
    }

    val colorActivo = when (estadoActual) {

        EstadoPedido.RECIBIDO -> OrangePrimary
        EstadoPedido.EN_PREPARACION -> YellowLogo
        EstadoPedido.LISTO -> GreenListo
        EstadoPedido.ENTREGADO -> TextMuted
        EstadoPedido.CANCELADO -> ErrorRed
    }

    // La cancelación no forma parte del flujo normal.
    val estadosProgreso = listOf(
        EstadoPedido.RECIBIDO,
        EstadoPedido.EN_PREPARACION,
        EstadoPedido.LISTO,
        EstadoPedido.ENTREGADO
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        estadosProgreso.forEach { paso ->

            val completado = paso.paso <= estadoActual.paso

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (completado) {
                            colorActivo
                        } else {
                            DarkSurfaceVariant
                        }
                    )
            )
        }
    }
}