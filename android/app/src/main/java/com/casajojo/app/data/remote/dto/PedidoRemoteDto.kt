package com.casajojo.app.data.remote.dto

// Solicitud de registro o actualización de cliente.
data class ClienteRequestDto(
    val nombre: String,
    val telefono: String,
    val activo: Boolean = true
)

// Datos del cliente registrado.
data class ClienteResponseDto(
    val idCliente: Int,
    val nombre: String,
    val telefono: String,
    val activo: Boolean
)

// Plato seleccionado del menú diario.
data class PedidoDetalleRequestDto(
    val idMenuDetalle: Int,
    val cantidad: Int = 1
)

// Solicitud para crear o actualizar un pedido.
data class PedidoRequestDto(
    val idCliente: Int,
    val idMenu: Int,
    val fechaMenu: String,
    val tipoCombinacion: String = "ESTANDAR",
    val porcionDobleEnsalada: Boolean = false,
    val horaRetiro: String,
    val observaciones: String = "",
    val detalles: List<PedidoDetalleRequestDto>
)

// Detalle de un pedido registrado.
data class PedidoDetalleResponseDto(
    val idPedidoDetalle: Int,
    val idMenuDetalle: Int,
    val idPlato: Int,
    val nombrePlato: String,
    val categoriaPlato: String,
    val precioUnitario: Int,
    val cantidad: Int,
    val subtotal: Long
)

// Información completa del pedido.
data class PedidoResponseDto(
    val idPedido: Int,
    val idCliente: Int,
    val nombreCliente: String,
    val telefonoCliente: String,
    val idMenu: Int,
    val fechaMenu: String,
    val tipoCombinacion: String,
    val porcionDobleEnsalada: Boolean,
    val horaRetiro: String,
    val observaciones: String,
    val precioTotal: Long,
    val estado: String,
    val fechaCreacion: String,
    val fechaActualizacion: String,
    val pedidoMasivo: Boolean,
    val detalles: List<PedidoDetalleResponseDto> = emptyList()
)