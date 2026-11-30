package com.casajojo.app.ui.screens.cliente

import android.app.TimePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.casajojo.app.model.OpcionMenu
import com.casajojo.app.model.Plato
import com.casajojo.app.ui.theme.DarkBackground
import com.casajojo.app.ui.theme.DarkSurface
import com.casajojo.app.ui.theme.ErrorRed
import com.casajojo.app.ui.theme.TextMuted
import com.casajojo.app.ui.theme.TextWhite
import com.casajojo.app.ui.theme.YellowLogo
import com.casajojo.app.viewmodel.CarritoViewModel
import com.casajojo.app.viewmodel.ClienteMenuViewModel
import com.casajojo.app.viewmodel.ClienteViewModel
import java.util.Locale

private data class ItemCarritoConEliminar(
    val idSlot: String,
    val plato: Plato,
    val precioCalculado: Int,
    val onEliminar: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarritoScreen(
    clienteViewModel: ClienteViewModel,
    menuViewModel: ClienteMenuViewModel,
    onVolverClick: () -> Unit,
    carritoViewModel: CarritoViewModel = viewModel()
) {
    val context = LocalContext.current

    val cliente by clienteViewModel.clienteIdentificado.collectAsState()
    val estadoMenu by menuViewModel.estado.collectAsState()
    val menuPublicado by menuViewModel.menuPublicado.collectAsState()

    val cargando by carritoViewModel.cargando.collectAsState()
    val error by carritoViewModel.error.collectAsState()
    val pedidoConfirmado by carritoViewModel.pedidoConfirmado.collectAsState()

    var horaRetiro by rememberSaveable { mutableStateOf("") }

    val bloqueado = cargando || pedidoConfirmado != null

    // Evita abandonar el carrito durante la confirmación.
    BackHandler(enabled = bloqueado) {}

    // Consolida los productos de la combinación seleccionada.
    val listaPedido = remember(estadoMenu) {
        mutableListOf<ItemCarritoConEliminar>().apply {

            if (estadoMenu.tipoCombinacion != OpcionMenu.SOLO_ENSALADA) {

                estadoMenu.proteina?.let {
                    add(
                        ItemCarritoConEliminar(
                            "proteina", it, it.precio
                        ) { menuViewModel.removerProteina() }
                    )
                }

                estadoMenu.platoFondo1?.let {
                    add(
                        ItemCarritoConEliminar(
                            "fondo1", it, it.precio
                        ) { menuViewModel.removerPlatoFondo1() }
                    )
                }

                if (estadoMenu.tipoCombinacion == OpcionMenu.DOBLE_PROTEINA) {

                    estadoMenu.platoFondo2?.let {
                        add(
                            ItemCarritoConEliminar(
                                "fondo2", it, it.precio
                            ) { menuViewModel.removerPlatoFondo2() }
                        )
                    }

                } else {

                    estadoMenu.acompanamiento1?.let {
                        add(
                            ItemCarritoConEliminar(
                                "acomp1", it, it.precio
                            ) { menuViewModel.removerAcompanamiento1() }
                        )
                    }

                    if (
                        estadoMenu.tipoCombinacion ==
                        OpcionMenu.DOBLE_ACOMPANAMIENTO
                    ) {
                        estadoMenu.acompanamiento2?.let {
                            add(
                                ItemCarritoConEliminar(
                                    "acomp2", it, it.precio
                                ) { menuViewModel.removerAcompanamiento2() }
                            )
                        }
                    }
                }
            }

            estadoMenu.ensalada?.let {

                val precio = if (estadoMenu.porcionDobleEnsalada) {
                    it.precio * 2
                } else {
                    it.precio
                }

                add(
                    ItemCarritoConEliminar(
                        "ensalada", it, precio
                    ) { menuViewModel.removerEnsalada() }
                )
            }

            estadoMenu.postre?.let {
                add(
                    ItemCarritoConEliminar(
                        "postre", it, it.precio
                    ) { menuViewModel.removerPostre() }
                )
            }

            estadoMenu.bebida?.let {
                add(
                    ItemCarritoConEliminar(
                        "bebida", it, it.precio
                    ) { menuViewModel.removerBebida() }
                )
            }
        }
    }

    // Abre el selector de hora de retiro.
    fun mostrarTimePicker() {

        if (bloqueado) return

        val horaActual = horaRetiro.substringBefore(":")
            .toIntOrNull() ?: 12

        val minutoActual = horaRetiro.substringAfter(":")
            .toIntOrNull() ?: 0

        TimePickerDialog(
            context,
            { _, hora, minuto ->

                horaRetiro = String.format(
                    Locale.ROOT,
                    "%02d:%02d",
                    hora,
                    minuto
                )

                carritoViewModel.limpiarError()
            },
            horaActual,
            minutoActual,
            true
        ).show()
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Resumen del Pedido",
                        color = YellowLogo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onVolverClick,
                        enabled = !bloqueado
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // SECCIÓN 1: DETALLE DE PRODUCTOS
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = DarkSurface
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {

                    Text(
                        text = "Detalle de Productos",
                        color = TextWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (listaPedido.isEmpty()) {

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No has seleccionado ningún plato aún.",
                                color = TextMuted,
                                fontSize = 14.sp
                            )
                        }

                    } else {

                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {
                            items(
                                items = listaPedido,
                                key = { it.idSlot }
                            ) { item ->

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.SpaceBetween,
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = item.plato.nombre,
                                            color = TextWhite,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            text = if (
                                                item.idSlot == "ensalada" &&
                                                estadoMenu.porcionDobleEnsalada
                                            ) {
                                                "ENSALADA - 2 porciones"
                                            } else {
                                                item.plato.categoria
                                            },
                                            color = YellowLogo,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    Text(
                                        text = "$${item.precioCalculado}",
                                        color = YellowLogo,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(
                                            horizontal = 8.dp
                                        )
                                    )

                                    // Elimina un producto del carrito.
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                ErrorRed.copy(alpha = 0.2f)
                                            )
                                            .clickable(enabled = !bloqueado) {
                                                item.onEliminar()
                                                carritoViewModel.limpiarError()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Eliminar plato",
                                            tint = ErrorRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(top = 10.dp),
                                    color = TextMuted.copy(alpha = 0.2f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // TOTAL DEL PEDIDO
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total a Pagar:",
                            color = TextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "$${estadoMenu.precioTotal}",
                            color = YellowLogo,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // SECCIÓN 2: DATOS DEL CLIENTE Y RETIRO
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = DarkSurface
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        text = "Datos para el Retiro en Local",
                        color = TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    CampoContacto(
                        valor = cliente?.nombre.orEmpty(),
                        etiqueta = "Nombre de quien retira",
                        icono = Icons.Default.Person
                    )

                    CampoContacto(
                        valor = cliente?.telefono.orEmpty(),
                        etiqueta = "Teléfono de contacto",
                        icono = Icons.Default.Phone
                    )

                    // Fecha correspondiente al menú seleccionado.
                    Text(
                        text = "Fecha de retiro: ${
                            menuPublicado?.fechaMenu ?: "No disponible"
                        }",
                        color = TextMuted,
                        fontSize = 13.sp
                    )

                    // SELECTOR DE HORA
                    Box(modifier = Modifier.fillMaxWidth()) {

                        OutlinedTextField(
                            value = if (horaRetiro.isBlank()) {
                                ""
                            } else {
                                "$horaRetiro hrs"
                            },
                            onValueChange = {},
                            readOnly = true,
                            label = {
                                Text(
                                    "Hora de retiro (09:00 - 15:00)",
                                    color = TextMuted
                                )
                            },
                            placeholder = {
                                Text(
                                    "Selecciona la hora",
                                    color = TextMuted
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = YellowLogo,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            textStyle = TextStyle(
                                color = TextWhite,
                                fontSize = 14.sp
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = YellowLogo,
                                unfocusedBorderColor =
                                    TextMuted.copy(alpha = 0.3f),
                                focusedContainerColor =
                                    DarkBackground.copy(alpha = 0.6f),
                                unfocusedContainerColor =
                                    DarkBackground.copy(alpha = 0.6f)
                            )
                        )

                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable(enabled = !bloqueado) {
                                    mostrarTimePicker()
                                }
                        )
                    }

                    // ERRORES DE VALIDACIÓN Y DEL SERVIDOR
                    error?.let { mensaje ->
                        Text(
                            text = mensaje,
                            color = ErrorRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // BOTÓN PARA REGISTRAR EL PEDIDO
            Button(
                onClick = {

                    carritoViewModel.confirmarPedido(
                        cliente = cliente,
                        menu = menuPublicado,
                        estadoMenu = estadoMenu,
                        platos = menuViewModel.obtenerPlatosSeleccionados(),
                        horaRetiro = horaRetiro
                    )
                },
                enabled = !bloqueado &&
                        listaPedido.isNotEmpty() &&
                        cliente != null &&
                        menuPublicado != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = YellowLogo,
                    contentColor = DarkBackground
                )
            ) {
                if (cargando) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = YellowLogo,
                        strokeWidth = 2.dp
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "Confirmando pedido...",
                        fontWeight = FontWeight.Bold
                    )

                } else {

                    Text(
                        text = "Confirmar Pedido",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }

    // DIÁLOGO DE ÉXITO CON LOS DATOS REALES DEL PEDIDO
    pedidoConfirmado?.let { pedido ->

        AlertDialog(
            onDismissRequest = {},
            containerColor = DarkSurface,
            title = {
                Text(
                    text = "¡Pedido Confirmado!",
                    color = YellowLogo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Tu pedido fue registrado correctamente.",
                        color = TextWhite,
                        fontSize = 14.sp
                    )

                    Text(
                        text = "Número de pedido: #${pedido.id}",
                        color = YellowLogo,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Fecha: ${pedido.fechaMenu}",
                        color = TextWhite
                    )

                    Text(
                        text = "Hora de retiro: ${pedido.horaRetiro.take(5)}",
                        color = TextWhite
                    )

                    Text(
                        text = "Total: $${pedido.precioTotal}",
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Gracias por comprar en La Casa de JoJo.",
                        color = TextMuted
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {

                        menuViewModel.vaciarCarrito()
                        carritoViewModel.limpiarConfirmacion()

                        horaRetiro = ""

                        onVolverClick()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = YellowLogo,
                        contentColor = DarkBackground
                    )
                ) {
                    Text(
                        text = "Aceptar",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

// Campo reutilizable para mostrar los datos del cliente.
@Composable
private fun CampoContacto(
    valor: String,
    etiqueta: String,
    icono: ImageVector
) {
    OutlinedTextField(
        value = valor,
        onValueChange = {},
        readOnly = true,
        label = {
            Text(etiqueta, color = TextMuted)
        },
        leadingIcon = {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = YellowLogo,
                modifier = Modifier.size(18.dp)
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        textStyle = TextStyle(
            color = TextWhite,
            fontSize = 14.sp
        ),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = YellowLogo,
            unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
            focusedContainerColor =
                DarkBackground.copy(alpha = 0.6f),
            unfocusedContainerColor =
                DarkBackground.copy(alpha = 0.6f)
        )
    )
}